const api = require('../../utils/api.js');

Page({
  data: {
    currentTab: 'all',
    appointments: [],
    allAppointments: []
  },

  onLoad() {
    this.loadAppointments();
  },

  onShow() {
    this.loadAppointments();
  },

  async loadAppointments() {
    try {
      const appointments = await api.getMyAppointments();
      const statusMap = {
        PENDING: { text: '待确认', class: 'PENDING' },
        CONFIRMED: { text: '已确认', class: 'CONFIRMED' },
        TREATED: { text: '已完成', class: 'TREATED' },
        CANCELLED: { text: '已取消', class: 'CANCELLED' }
      };
      const timeSlotMap = {
        MORNING: '上午',
        AFTERNOON: '下午',
        EVENING: '晚上'
      };

      const processed = (appointments || []).map(item => ({
        ...item,
        statusText: statusMap[item.status]?.text || item.status,
        timeSlotText: timeSlotMap[item.timeSlot] || item.timeSlot
      }));

      this.setData({
        allAppointments: processed,
        appointments: processed
      });
      this.filterAppointments();
    } catch (err) {
      console.error('Load appointments failed:', err);
    }
  },

  switchTab(e) {
    const tab = e.currentTarget.dataset.tab;
    this.setData({ currentTab: tab });
    this.filterAppointments();
  },

  filterAppointments() {
    const tab = this.data.currentTab;
    if (tab === 'all') {
      this.setData({ appointments: this.data.allAppointments });
    } else {
      const filtered = this.data.allAppointments.filter(item => item.status === tab);
      this.setData({ appointments: filtered });
    }
  },

  goBack() {
    wx.navigateBack();
  },

  goToAppointment() {
    wx.navigateTo({ url: '/pages/appointment/appointment' });
  },

  cancelAppointment(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '提示',
      content: '确定要取消该预约吗？',
      success: async (res) => {
        if (res.confirm) {
          try {
            await api.cancelAppointment(id);
            wx.showToast({ title: '已取消', icon: 'success' });
            this.loadAppointments();
          } catch (err) {
            wx.showToast({ title: '取消失败', icon: 'none' });
          }
        }
      }
    });
  },

  viewRecord(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({ url: '/pages/medical-record-detail/medical-record-detail?id=' + id });
  }
});
