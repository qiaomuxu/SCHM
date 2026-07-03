const api = require('../../utils/api.js');

Page({
  data: {
    userInfo: null,
    stats: {
      pendingCount: 0,
      confirmedCount: 0,
      completedCount: 0
    }
  },

  onLoad() {
    this.loadUserInfo();
    this.loadStats();
  },

  onShow() {
    this.loadUserInfo();
    this.loadStats();
  },

  async loadUserInfo() {
    // 先从缓存快速展示
    const cached = wx.getStorageSync('userInfo');
    if (cached) this.setData({ userInfo: cached });
    // 再从后端获取最新数据（含身高体重等）
    try {
      const userInfo = await api.getUserInfo();
      if (userInfo) {
        this.setData({ userInfo });
        wx.setStorageSync('userInfo', userInfo);
      }
    } catch (err) {
      console.error('获取用户信息失败:', err);
    }
  },

  async loadStats() {
    try {
      const appointments = await api.getMyAppointments() || [];
      const stats = {
        pendingCount: appointments.filter(a => a.status === 'PENDING').length,
        confirmedCount: appointments.filter(a => a.status === 'CONFIRMED').length,
        completedCount: appointments.filter(a => a.status === 'TREATED').length
      };
      this.setData({ stats });
    } catch (err) {
      console.error('Load stats failed:', err);
    }
  },

  editProfile() {
    wx.navigateTo({ url: '/pages/profile-edit/profile-edit' });
  },

  goToMyAppointments() {
    wx.navigateTo({ url: '/pages/my-appointments/my-appointments' });
  },

  goToMedicalRecords() {
    wx.navigateTo({ url: '/pages/medical-records/medical-records' });
  },

  goToFeedback() {
    wx.navigateTo({ url: '/pages/feedback/feedback' });
  },

  goToAbout() {
    wx.showModal({
      title: '校园健康管理系统',
      content: '版本：1.0.0\n\n一款专为校园师生打造的便捷健康服务平台，提供预约挂号、健康资讯、AI健康咨询等服务。',
      showCancel: false
    });
  },

  logout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          wx.clearStorageSync();
          wx.redirectTo({ url: '/pages/login/login' });
        }
      }
    });
  }
});
