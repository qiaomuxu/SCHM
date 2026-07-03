const api = require('../../utils/api.js');

const CATEGORY_MAP = {
  MENTAL_HEALTH: { name: '心理健康' },
  DIET: { name: '饮食健康' },
  COMMON_ILLNESS: { name: '常见疾病' },
  EXERCISE: { name: '运动健身' }
};

Page({
  data: {
    userInfo: null,
    currentDate: '',
    recentAppointments: [],
    newsList: [],
    weather: { icon: '☀️', temp: 22, text: '天气宜人', tip: '' }
  },

  onLoad() {
    this.setData({ currentDate: this.formatDate() });
    this.checkLoginAndLoad();
    this.loadWeather();
  },

  onShow() {
    this.checkLoginAndLoad();
  },

  formatDate() {
    const now = new Date();
    const month = now.getMonth() + 1;
    const day = now.getDate();
    const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'];
    const weekDay = weekDays[now.getDay()];
    return `${month}月${day}日 ${weekDay}`;
  },

  loadWeather() {
    const month = new Date().getMonth() + 1;
    const weatherData = {
      3: { icon: '🌤', temp: 18, text: '春暖花开', tip: '春季温差大，注意增减衣物' },
      4: { icon: '🌦', temp: 22, text: '春雨绵绵', tip: '出门记得带伞哦' },
      5: { icon: '☀️', temp: 26, text: '初夏微风', tip: '适合户外运动，做好防晒' },
      6: { icon: '☀️', temp: 30, text: '夏日炎炎', tip: '多喝水，注意防暑' },
      7: { icon: '🌤', temp: 33, text: '盛夏高温', tip: '避免正午外出，注意防暑降温' },
      8: { icon: '🌧', temp: 31, text: '夏末多雨', tip: '雷雨天气注意安全' },
      9: { icon: '🍂', temp: 26, text: '秋高气爽', tip: '适宜运动，注意皮肤保湿' },
      10: { icon: '🍁', temp: 20, text: '深秋微凉', tip: '早晚温差大，注意保暖' },
      11: { icon: '🌨', temp: 12, text: '初冬寒意', tip: '天气转凉，及时添衣' },
      12: { icon: '❄️', temp: 5, text: '寒冬腊月', tip: '注意保暖，预防感冒' },
      1: { icon: '❄️', temp: 3, text: '数九寒天', tip: '注意保暖，多喝热水' },
      2: { icon: '☁️', temp: 8, text: '乍暖还寒', tip: '注意倒春寒，别急着减衣' }
    };
    const w = weatherData[month] || { icon: '☀️', temp: 22, text: '天气宜人', tip: '祝您身体健康' };
    this.setData({ weather: w });
  },

  checkLoginAndLoad() {
    const token = wx.getStorageSync('token');
    const userInfo = wx.getStorageSync('userInfo');

    if (!token) {
      wx.redirectTo({ url: '/pages/login/login' });
      return;
    }

    this.setData({ userInfo: userInfo });
    this.loadData();
  },

  async loadData() {
    try {
      const [appointments, news] = await Promise.all([
        api.getMyAppointments().catch(() => []),
        api.getNews().catch(() => [])
      ]);

      const statusMap = {
        PENDING: { text: '待确认', class: 'PENDING' },
        CONFIRMED: { text: '已确认', class: 'CONFIRMED' },
        TREATED: { text: '已完成', class: 'TREATED' },
        CANCELLED: { text: '已取消', class: 'CANCELLED' }
      };

      const timeSlotMap = {
        MORNING: '上午',
        AFTERNOON: '下午',
        EVENING: '晚上'
      };

      const recentAppointments = (appointments || []).slice(0, 3).map(item => ({
        ...item,
        statusText: statusMap[item.status]?.text || item.status,
        statusClass: statusMap[item.status]?.class || '',
        timeSlotText: timeSlotMap[item.timeSlot] || item.timeSlot
      }));

      const processedNews = await Promise.all((news || []).slice(0, 5).map(async item => {
        const catConfig = CATEGORY_MAP[item.category] || {};
        const coverUrl = item.cover ? api.getImageUrl(item.cover) : '';
        // 预加载图片，获取本地临时路径
        const localCover = await api.preloadImage(coverUrl);
        return {
          ...item,
          categoryName: catConfig.name || item.category,
          catBg: catConfig.bg || '#f0f2ff',
          catColor: catConfig.color || '#667eea',
          coverUrl: localCover || coverUrl
        };
      }));
      this.setData({
        recentAppointments,
        newsList: processedNews
      });
    } catch (err) {
      console.error('Load data failed:', err);
    }
  },

  onLogout() {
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
  },

  goToAppointment() {
    wx.navigateTo({ url: '/pages/appointment/appointment' });
  },

  goToMyAppointments() {
    wx.navigateTo({ url: '/pages/my-appointments/my-appointments' });
  },

  goToNews() {
    wx.navigateTo({ url: '/pages/news/news' });
  },

  goToNewsDetail(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({ url: '/pages/news-detail/news-detail?id=' + id });
  },

  goToChat() {
    wx.navigateTo({ url: '/pages/chat/chat' });
  },

  goToProfile() {
    wx.navigateTo({ url: '/pages/profile/profile' });
  },

  goToHealthData() {
    wx.navigateTo({ url: '/pages/health-data/health-data' });
  },

  onNewsImageError(e) {
    const index = e.currentTarget.dataset.index;
    const item = this.data.newsList[index];
    console.error('首页图片加载失败:', item?.coverUrl, e.detail);
    const key = `newsList[${index}].coverUrl`;
    this.setData({ [key]: '' });
  }
});
