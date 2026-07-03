const api = require('../../utils/api.js');

const CATEGORY_MAP = {
  MENTAL_HEALTH: { name: '心理健康', color: '#667eea', bg: '#f0f2ff' },
  DIET: { name: '饮食健康', color: '#52c41a', bg: '#f6ffed' },
  COMMON_ILLNESS: { name: '常见疾病', color: '#fa8c16', bg: '#fff7e6' },
  EXERCISE: { name: '运动健身', color: '#ff6b6b', bg: '#fff1f0' }
};

Page({
  data: {
    currentCategory: 'all',
    newsList: [],
    allNews: [],
    CATEGORY_MAP: CATEGORY_MAP
  },

  onLoad() {
    this.loadNews();
  },

  async loadNews() {
    try {
      const news = await api.getNews();
      const processed = await Promise.all((news || []).map(async item => {
        const catConfig = CATEGORY_MAP[item.category] || {};
        const coverUrl = item.cover ? api.getImageUrl(item.cover) : '';
        // 预加载图片，获取本地临时路径
        const localCover = await api.preloadImage(coverUrl);
        return {
          ...item,
          createTime: item.createTime ? item.createTime.split(' ')[0] : '',
          categoryName: catConfig.name || item.category,
          catBg: catConfig.bg || '#f0f2ff',
          catColor: catConfig.color || '#667eea',
          coverUrl: localCover || coverUrl
        };
      }));
      this.setData({
        allNews: processed,
        newsList: processed
      });
      this.filterNews();
    } catch (err) {
      console.error('Load news failed:', err);
    }
  },

  switchCategory(e) {
    const category = e.currentTarget.dataset.category;
    this.setData({ currentCategory: category });
    this.filterNews();
  },

  filterNews() {
    const category = this.data.currentCategory;
    if (category === 'all') {
      this.setData({ newsList: this.data.allNews });
    } else {
      const filtered = this.data.allNews.filter(item => item.category === category);
      this.setData({ newsList: filtered });
    }
  },

  onImageError(e) {
    const index = e.currentTarget.dataset.index;
    const item = this.data.newsList[index];
    console.error('图片加载失败:', item?.coverUrl, e.detail);
    const key = `newsList[${index}].coverUrl`;
    this.setData({ [key]: '' });
  },

  goBack() {
    wx.navigateBack();
  },

  viewDetail(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({ url: '/pages/news-detail/news-detail?id=' + id });
  }
});
