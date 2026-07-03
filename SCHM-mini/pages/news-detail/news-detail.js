const api = require('../../utils/api.js');

const CATEGORY_MAP = {
  MENTAL_HEALTH: { name: '心理健康', color: '#667eea', bg: '#f0f2ff' },
  DIET: { name: '饮食健康', color: '#52c41a', bg: '#f6ffed' },
  COMMON_ILLNESS: { name: '常见疾病', color: '#fa8c16', bg: '#fff7e6' },
  EXERCISE: { name: '运动健身', color: '#ff6b6b', bg: '#fff1f0' }
};

Page({
  data: {
    news: null,
    loading: true,
    CATEGORY_MAP: CATEGORY_MAP
  },

  onLoad(options) {
    if (options.id) {
      this.loadNewsDetail(options.id);
    }
  },

  async loadNewsDetail(id) {
    try {
      wx.showLoading({ title: '加载中...' });
      const news = await api.getNewsDetail(id);
      if (news) {
        const catConfig = CATEGORY_MAP[news.category] || {};
        news.categoryName = catConfig.name || news.category;
        news.catBg = catConfig.bg || '#f0f2ff';
        news.catColor = catConfig.color || '#667eea';
        const coverUrl = news.cover ? api.getImageUrl(news.cover) : '';
        // 预加载图片，获取本地临时路径
        const localCover = await api.preloadImage(coverUrl);
        news.coverImg = localCover || coverUrl;
      }
      this.setData({
        news: news,
        loading: false
      });
      wx.hideLoading();
    } catch (err) {
      wx.hideLoading();
      console.error('Load news detail failed:', err);
      wx.showToast({
        title: '加载失败',
        icon: 'none'
      });
      setTimeout(() => {
        wx.navigateBack();
      }, 1500);
    }
  },

  goBack() {
    wx.navigateBack();
  },

  onCoverError(e) {
    console.error('详情页图片加载失败:', this.data.news?.coverImg, e.detail);
    this.setData({ 'news.coverImg': '' });
  }
});
