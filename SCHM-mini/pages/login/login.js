const api = require('../../utils/api.js');

Page({
  data: {
    showLoginForm: false,
    isRegister: false,
    username: '',
    password: '',
    regUsername: '',
    regPassword: '',
    regPhone: '',
    regStudentNo: '',
    regGender: 1,
    loading: false
  },

  onLoad() {
    const token = wx.getStorageSync('token');
    if (token) {
      wx.reLaunch({ url: '/pages/index/index' });
    }
  },

  onInput(e) {
    const field = e.currentTarget.dataset.field;
    this.setData({ [field]: e.detail.value });
  },

  onWechatLogin() {
    wx.showLoading({ title: '登录中...' });
    wx.login({
      success: async (loginRes) => {
        if (loginRes.code) {
          try {
            const result = await api.wechatLogin({
              code: loginRes.code, nickname: '微信用户', avatarUrl: '', gender: 0
            });
            wx.hideLoading();
            wx.setStorageSync('token', result.token);
            wx.setStorageSync('userInfo', result.userInfo);
            if (result.userInfo && result.userInfo.phone) {
              wx.showToast({ title: '登录成功', icon: 'success' });
              setTimeout(() => wx.reLaunch({ url: '/pages/index/index' }), 1500);
            } else {
              wx.showModal({
                title: '提示', content: '请先完善您的个人资料',
                showCancel: false,
                success: () => wx.reLaunch({ url: '/pages/profile-edit/profile-edit' })
              });
            }
          } catch (err) {
            wx.hideLoading();
            wx.showToast({ title: err.message || '微信登录失败', icon: 'none', duration: 2000 });
          }
        } else {
          wx.hideLoading();
          wx.showToast({ title: '微信登录失败', icon: 'none' });
        }
      },
      fail: () => {
        wx.hideLoading();
        wx.showModal({
          title: '微信登录不可用',
          content: '当前环境无法连接微信服务器，请使用账号密码登录',
          showCancel: false,
          success: () => this.setData({ showLoginForm: true, isRegister: false })
        });
      }
    });
  },

  switchToLogin() { this.setData({ showLoginForm: true, isRegister: false }); },
  switchToRegister() { this.setData({ showLoginForm: true, isRegister: true }); },
  backToWechat() { this.setData({ showLoginForm: false, isRegister: false }); },

  async handleLogin() {
    const { username, password } = this.data;
    if (!username || !password) {
      wx.showToast({ title: '请填写账号和密码', icon: 'none' });
      return;
    }
    this.setData({ loading: true });
    try {
      const result = await api.login({ username, password, userType: 'STUDENT' });
      wx.setStorageSync('token', result.token);
      try {
        const fullInfo = await api.getUserInfo();
        wx.setStorageSync('userInfo', fullInfo || result);
      } catch { wx.setStorageSync('userInfo', result); }
      wx.showToast({ title: '登录成功', icon: 'success' });
      setTimeout(() => wx.reLaunch({ url: '/pages/index/index' }), 1500);
    } catch (err) {
      wx.showToast({ title: err.message || '登录失败', icon: 'none' });
    } finally { this.setData({ loading: false }); }
  },

  async handleRegister() {
    const { regUsername, regPassword, regPhone, regStudentNo, regGender } = this.data;
    if (!regUsername || !regPassword || !regPhone || !regStudentNo) {
      wx.showToast({ title: '请填写完整信息', icon: 'none' }); return;
    }
    this.setData({ loading: true });
    try {
      await api.register({ username: regUsername, password: regPassword, phone: regPhone, studentNo: regStudentNo, gender: regGender });
      wx.showToast({ title: '注册成功，请登录', icon: 'success' });
      this.setData({ isRegister: false, username: regPhone, password: '' });
    } catch (err) {
      wx.showToast({ title: err.message || '注册失败', icon: 'none' });
    } finally { this.setData({ loading: false }); }
  },

  onGenderChange(e) { this.setData({ regGender: e.detail.value }); }
});
