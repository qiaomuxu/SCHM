const api = require('../../utils/api.js');

Page({
  data: {
    record: null,
    loading: false
  },

  onLoad(options) {
    if (options.id) {
      this.loadRecord(options.id);
    }
  },

  async loadRecord(id) {
    this.setData({ loading: true });
    try {
      const record = await api.getMedicalRecord(id);
      this.setData({ record });
    } catch (err) {
      console.error('Load record failed:', err);
      wx.showToast({ title: '加载失败', icon: 'none' });
    } finally {
      this.setData({ loading: false });
    }
  },

  goBack() {
    wx.navigateBack();
  }
});
