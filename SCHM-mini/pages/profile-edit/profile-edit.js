const api = require('../../utils/api.js');

Page({
  data: {
    userInfo: null,
    genderOptions: [
      { label: '男', value: 1 },
      { label: '女', value: 2 }
    ],
    formData: {
      avatar: 'https://mmbiz.qpic.cn/mmbiz/icTdbqWNOwNRna42FI242Lcia07jQodd2FJGIYQfG0LAJGFxM4Fbnp6ORQy2XB10kwKJSZSUoAXiaBKu7ib7Voviahig/0',
      realName: '',
      phone: '',
      studentNo: '',
      gender: 1,
      height: '',
      weight: ''
    }
  },

  onLoad() {
    this.loadUserInfo();
  },

  async loadUserInfo() {
    // 先从缓存加载
    const cached = wx.getStorageSync('userInfo');
    const data = cached || {};
    // 再从后端获取最新数据
    try {
      const userInfo = await api.getUserInfo();
      if (userInfo) {
        Object.assign(data, userInfo);
        wx.setStorageSync('userInfo', userInfo);
      }
    } catch (err) {
      console.error('获取用户信息失败:', err);
    }
    this.setData({
      userInfo: data,
      formData: {
        avatar: data.avatar || 'https://mmbiz.qpic.cn/mmbiz/icTdbqWNOwNRna42FI242Lcia07jQodd2FJGIYQfG0LAJGFxM4Fbnp6ORQy2XB10kwKJSZSUoAXiaBKu7ib7Voviahig/0',
        realName: data.realName || '',
        phone: data.phone || '',
        studentNo: data.studentNo || '',
        gender: data.gender || 1,
        height: data.height || '',
        weight: data.weight || ''
      }
    });
  },

  chooseAvatar() {
    wx.chooseMedia({
      count: 1,
      mediaType: ['image'],
      sourceType: ['album', 'camera'],
      success: (res) => {
        const tempFilePath = res.tempFiles[0].tempFilePath;
        this.setData({
          'formData.avatar': tempFilePath
        });
      },
      fail: (err) => {
        console.error('Choose avatar failed:', err);
        wx.showToast({
          title: '请允许访问相册',
          icon: 'none'
        });
      }
    });
  },

  onNameInput(e) {
    this.setData({
      'formData.realName': e.detail.value
    });
  },

  onPhoneInput(e) {
    this.setData({
      'formData.phone': e.detail.value
    });
  },

  onStudentNoInput(e) {
    this.setData({
      'formData.studentNo': e.detail.value
    });
  },

  onGenderChange(e) {
    this.setData({
      'formData.gender': parseInt(e.detail.value) + 1
    });
  },

  onHeightInput(e) {
    this.setData({
      'formData.height': e.detail.value
    });
  },

  onWeightInput(e) {
    this.setData({
      'formData.weight': e.detail.value
    });
  },

  goBack() {
    wx.navigateBack();
  },

  async saveProfile() {
    const { formData } = this.data;

    if (!formData.realName) {
      wx.showToast({ title: '请输入姓名', icon: 'none' });
      return;
    }

    if (!formData.phone) {
      wx.showToast({ title: '请输入手机号', icon: 'none' });
      return;
    }

    if (!/^1[3-9]\d{9}$/.test(formData.phone)) {
      wx.showToast({ title: '手机号格式不正确', icon: 'none' });
      return;
    }

    try {
      wx.showLoading({ title: '保存中...' });

      const updateData = {
        realName: formData.realName,
        phone: formData.phone,
        studentNo: formData.studentNo,
        gender: formData.gender,
        height: parseInt(formData.height) || 0,
        weight: parseInt(formData.weight) || 0
      };

      await api.updateUserInfo(updateData);

      const userInfo = wx.getStorageSync('userInfo');
      const updatedUserInfo = {
        ...userInfo,
        ...formData
      };
      wx.setStorageSync('userInfo', updatedUserInfo);

      wx.hideLoading();
      wx.showToast({
        title: '保存成功',
        icon: 'success'
      });

      setTimeout(() => {
        wx.reLaunch({
          url: '/pages/index/index'
        });
      }, 1500);
    } catch (err) {
      wx.hideLoading();
      console.error('Save profile failed:', err);
      wx.showToast({
        title: '保存失败',
        icon: 'none'
      });
    }
  }
});
