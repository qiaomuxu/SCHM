const api = require('../../utils/api.js');

Page({
  data: {
    records: [],
    loading: false
  },

  onLoad() {
    this.loadRecords();
  },

  onShow() {
    this.loadRecords();
  },

  async loadRecords() {
    this.setData({ loading: true });
    try {
      const records = await api.getMedicalRecords();
      this.setData({ records: records || [] });
    } catch (err) {
      console.error('Load records failed:', err);
      wx.showToast({ title: '加载失败', icon: 'none' });
    } finally {
      this.setData({ loading: false });
    }
  },

  viewDetail(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: '/pages/medical-record-detail/medical-record-detail?id=' + id
    });
  }
});
