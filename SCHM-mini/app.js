const api = require('./utils/api.js');

App({
  onLaunch() {
    const logs = wx.getStorageSync('logs') || [];
    logs.unshift(Date.now());
    wx.setStorageSync('logs', logs);
  },

  globalData: {
    userInfo: wx.getStorageSync('userInfo') || null,
    isLoggedIn: !!wx.getStorageSync('token')
  },

  checkLogin() {
    const token = wx.getStorageSync('token');
    if (!token) {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      });
      setTimeout(() => {
        wx.navigateTo({
          url: '/pages/login/login'
        });
      }, 1500);
      return false;
    }
    return true;
  }
});
