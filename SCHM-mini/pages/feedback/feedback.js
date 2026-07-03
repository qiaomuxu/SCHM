const api = require('../../utils/api.js');

Page({
  data: {
    feedbackType: 0,
    typeOptions: [
      { label: '功能建议', value: 0 },
      { label: '体验问题', value: 1 },
      { label: '其他反馈', value: 2 }
    ],
    content: '',
    contact: ''
  },

  onTypeChange(e) {
    this.setData({
      feedbackType: parseInt(e.detail.value)
    });
  },

  onContentInput(e) {
    this.setData({
      content: e.detail.value
    });
  },

  onContactInput(e) {
    this.setData({
      contact: e.detail.value
    });
  },

  goBack() {
    wx.navigateBack();
  },

  async submitFeedback() {
    const { content, contact, feedbackType } = this.data;

    if (!content) {
      wx.showToast({ title: '请输入反馈内容', icon: 'none' });
      return;
    }

    if (content.length < 10) {
      wx.showToast({ title: '反馈内容至少10个字', icon: 'none' });
      return;
    }

    try {
      wx.showLoading({ title: '提交中...' });
      await api.submitFeedback({
        type: feedbackType,
        content: content,
        contact: contact
      });

      wx.hideLoading();
      wx.showToast({
        title: '提交成功',
        icon: 'success'
      });

      setTimeout(() => {
        wx.navigateBack();
      }, 1500);
    } catch (err) {
      wx.hideLoading();
      console.error('Submit feedback failed:', err);
      wx.showToast({
        title: '提交失败',
        icon: 'none'
      });
    }
  }
});
