const api = require('../../utils/api.js');

Page({
  data: {
    phone: '',
    password: '',
    confirmPassword: '',
    username: '',
    studentNo: '',
    gender: 1
  },

  onPhoneInput(e) {
    this.setData({ phone: e.detail.value });
  },

  onPasswordInput(e) {
    this.setData({ password: e.detail.value });
  },

  onConfirmPasswordInput(e) {
    this.setData({ confirmPassword: e.detail.value });
  },

  onUsernameInput(e) {
    this.setData({ username: e.detail.value });
  },

  onStudentNoInput(e) {
    this.setData({ studentNo: e.detail.value });
  },

  onGenderChange(e) {
    this.setData({ gender: parseInt(e.detail.value) });
  },

  async onRegister() {
    const { phone, password, confirmPassword, username, studentNo } = this.data;

    if (!phone || !password || !username || !studentNo) {
      wx.showToast({ title: '请填写完整信息', icon: 'none' });
      return;
    }

    if (password !== confirmPassword) {
      wx.showToast({ title: '两次密码不一致', icon: 'none' });
      return;
    }

    if (password.length < 6) {
      wx.showToast({ title: '密码至少6位', icon: 'none' });
      return;
    }

    try {
      wx.showLoading({ title: '注册中...' });
      await api.register({
        phone: phone,
        password: password,
        username: username,
        studentNo: studentNo,
        gender: this.data.gender,
        userType: 'STUDENT'
      });

      wx.hideLoading();
      wx.showToast({
        title: '注册成功',
        icon: 'success'
      });

      setTimeout(() => {
        wx.navigateBack();
      }, 1500);
    } catch (err) {
      wx.hideLoading();
      console.error('Register failed:', err);
    }
  },

  onLogin() {
    wx.navigateBack();
  }
});
