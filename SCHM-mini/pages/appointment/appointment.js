const api = require('../../utils/api.js');

Page({
  data: {
    step: 1,
    departments: [],
    doctors: [],
    schedules: [],
    availableDates: [],
    selectedDepartment: null,
    selectedDoctor: null,
    selectedSchedule: null,
    selectedDate: '',
    selectedDateStr: '',
    selectedTimeSlot: '',
    timeSlotText: '',
    symptoms: '',
    loadingSchedule: false,
    canNext: false
  },

  async onLoad(options) {
    await this.loadDepartments();
    // 从搜索结果跳转时，自动选中科室或医生
    if (options && options.deptId) {
      const dept = this.data.departments.find(d => d.id == options.deptId);
      if (dept) this.selectDepartment({ currentTarget: { dataset: { item: dept } } });
    } else if (options && options.doctorId) {
      const doctors = await api.getAllDoctors();
      const doc = doctors.find(d => d.id == options.doctorId);
      if (doc) {
        const dept = this.data.departments.find(d => d.id == doc.departmentId);
        if (dept) {
          this.selectDepartment({ currentTarget: { dataset: { item: dept } } });
          this.data.doctors = doctors.filter(d => d.departmentId == dept.id);
          this.setData({ doctors: this.data.doctors });
          setTimeout(() => this.selectDoctor({ currentTarget: { dataset: { item: doc } } }), 100);
        }
      }
    }
    this.generateDates();
  },

  generateDates() {
    const dates = [];
    const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'];
    for (let i = 0; i < 7; i++) {
      const date = new Date();
      date.setDate(date.getDate() + i);
      const dateStr = date.toISOString().split('T')[0];
      dates.push({
        date: dateStr,
        day: date.getDate(),
        weekDay: weekDays[date.getDay()],
        monthDay: `${date.getMonth() + 1}月${date.getDate()}日`
      });
    }
    this.setData({ availableDates: dates });
  },

  async loadDepartments() {
    try {
      const departments = await api.getDepartments();
      this.setData({ departments: departments || [] });
    } catch (err) {
      console.error('Load departments failed:', err);
    }
  },

  async selectDepartment(e) {
    const item = e.currentTarget.dataset.item;
    this.setData({
      selectedDepartment: item,
      canNext: true
    });
  },

  async nextStep() {
    if (this.data.step === 1 && this.data.selectedDepartment) {
      await this.loadDoctors();
      this.setData({ step: 2 });
    } else if (this.data.step === 2) {
      if (!this.data.selectedDoctor || !this.data.selectedDate || !this.data.selectedTimeSlot) {
        wx.showToast({ title: '请完成选择', icon: 'none' });
        return;
      }
      this.setData({ loadingSchedule: true });
      await this.loadSchedule();
      this.setData({ loadingSchedule: false, step: 3, canNext: true });
    }
  },

  async loadDoctors() {
    try {
      const doctors = await api.getDoctors(this.data.selectedDepartment.id);
      this.setData({ doctors: doctors || [] });
    } catch (err) {
      console.error('Load doctors failed:', err);
    }
  },

  async loadSchedule() {
    try {
      const schedules = await api.getSchedules(
        this.data.selectedDoctor.id,
        this.data.selectedDate
      );
      const schedulesList = schedules || [];
      const matchingSchedule = schedulesList.find(s => s.timeSlot === this.data.selectedTimeSlot);
      this.setData({ selectedSchedule: matchingSchedule, schedules: schedulesList });

      if (!matchingSchedule) {
        wx.showToast({
          title: '该时段暂无可用排班',
          icon: 'none',
          duration: 2000
        });
      }
    } catch (err) {
      console.error('Load schedule failed:', err);
      wx.showToast({ title: '加载排班失败', icon: 'none' });
    }
  },

  selectDoctor(e) {
    const item = e.currentTarget.dataset.item;
    this.setData({ selectedDoctor: item });
    this.checkCanNext();
  },

  getTimeSlotStatus(slot, dateStr) {
    const now = new Date();
    const hour = now.getHours();
    const today = now.toISOString().split('T')[0];
    if (dateStr !== today) return 'available';
    if (slot === 'MORNING' && hour < 12) return 'available';
    if (slot === 'AFTERNOON' && hour < 18) return 'available';
    if (slot === 'EVENING' && hour < 22) return 'available';
    return 'disabled';
  },

  selectDate(e) {
    const dateObj = e.currentTarget.dataset.date;
    const dateItem = this.data.availableDates.find(d => d.date === dateObj);
    const slotStatus = {};
    ['MORNING', 'AFTERNOON', 'EVENING'].forEach(s => {
      slotStatus[s] = this.getTimeSlotStatus(s, dateObj);
    });
    this.setData({
      selectedDate: dateObj,
      selectedDateStr: dateItem ? `${dateItem.monthDay} ${dateItem.weekDay}` : dateObj,
      selectedTimeSlot: '',
      timeSlotText: '',
      slotStatus: slotStatus
    });
    this.checkCanNext();
  },

  selectTimeSlot(e) {
    const slot = e.currentTarget.dataset.slot;
    if (this.data.slotStatus && this.data.slotStatus[slot] === 'disabled') return;
    const slotText = slot === 'MORNING' ? '上午' : slot === 'AFTERNOON' ? '下午' : '晚上';
    this.setData({
      selectedTimeSlot: slot,
      timeSlotText: slotText
    });
    this.checkCanNext();
  },

  checkCanNext() {
    const canNext = this.data.selectedDoctor && this.data.selectedDate && this.data.selectedTimeSlot;
    this.setData({ canNext });
  },

  onSymptomsInput(e) {
    this.setData({ symptoms: e.detail.value });
  },

  goBack() {
    if (this.data.step > 1) {
      this.setData({ step: this.data.step - 1, canNext: true });
    } else {
      wx.navigateBack();
    }
  },

  async submitAppointment() {
    if (!this.data.canNext) {
      wx.showToast({ title: '请选择完整信息', icon: 'none' });
      return;
    }

    if (!this.data.selectedSchedule) {
      wx.showToast({ title: '该时段暂无排班', icon: 'none' });
      return;
    }

    try {
      wx.showLoading({ title: '提交中...' });
      await api.createAppointment({
        doctorId: this.data.selectedDoctor.id,
        departmentId: this.data.selectedDepartment.id,
        scheduleId: this.data.selectedSchedule.id,
        appointmentDate: this.data.selectedDate,
        timeSlot: this.data.selectedTimeSlot,
        symptoms: this.data.symptoms || ''
      });
      wx.hideLoading();

      wx.showToast({
        title: '预约成功',
        icon: 'success'
      });

      setTimeout(() => {
        wx.redirectTo({ url: '/pages/my-appointments/my-appointments' });
      }, 1500);
    } catch (err) {
      wx.hideLoading();
      console.error('Submit appointment failed:', err);
      wx.showToast({
        title: '预约失败: ' + (err.message || '请重试'),
        icon: 'none',
        duration: 3000
      });
    }
  }
});
