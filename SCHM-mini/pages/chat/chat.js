const api = require('../../utils/api.js');

Page({
  data: {
    messages: [],
    inputText: '',
    quickReplies: [
      '最近总是失眠怎么办？',
      '如何提高免疫力？',
      '头痛应该注意什么？',
      '健康的饮食习惯'
    ]
  },

  onLoad() {
    this.loadChatHistory();
  },

  loadChatHistory() {
    const history = wx.getStorageSync('chatHistory') || [];
    this.setData({ messages: history });
  },

  saveChatHistory() {
    wx.setStorageSync('chatHistory', this.data.messages);
  },

  onInput(e) {
    this.setData({ inputText: e.detail.value });
  },

  async sendMessage() {
    const text = this.data.inputText.trim();
    if (!text) return;

    const userMessage = {
      id: Date.now(),
      role: 'user',
      content: text,
      time: this.formatTime(new Date())
    };

    this.setData({
      messages: [...this.data.messages, userMessage],
      inputText: ''
    });

    this.saveChatHistory();
    this.scrollToBottom();

    try {
      wx.showLoading({ title: '思考中...' });
      const response = await api.chat(text);
      wx.hideLoading();

      const aiMessage = {
        id: Date.now() + 1,
        role: 'assistant',
        content: response.response || this.getSmartReply(text),
        time: this.formatTime(new Date())
      };

      this.setData({
        messages: [...this.data.messages, aiMessage]
      });

      this.saveChatHistory();
      this.scrollToBottom();
    } catch (err) {
      wx.hideLoading();
      const aiMessage = {
        id: Date.now() + 1,
        role: 'assistant',
        content: this.getSmartReply(text),
        time: this.formatTime(new Date())
      };
      this.setData({
        messages: [...this.data.messages, aiMessage]
      });
      this.saveChatHistory();
      this.scrollToBottom();
    }
  },

  sendQuickQuestion(e) {
    const q = e.currentTarget.dataset.q;
    this.setData({ inputText: q }, () => {
      this.sendMessage();
    });
  },

  getSmartReply(question) {
    const q = question.toLowerCase();
    if (q.includes('失眠') || q.includes('睡眠')) {
      return '改善睡眠的建议：\n1. 保持规律作息时间\n2. 睡前避免使用电子设备\n3. 营造安静的睡眠环境\n4. 睡前喝温牛奶或蜂蜜水\n5. 适当运动但避免临睡前剧烈运动\n\n如果失眠持续，建议就医检查。';
    }
    if (q.includes('免疫') || q.includes('抵抗力')) {
      return '提高免疫力的方法：\n1. 保证充足睡眠（7-8小时）\n2. 均衡饮食，多吃蔬果\n3. 适度运动\n4. 保持心情愉快\n5. 补充维生素C和D\n6. 多喝水，保持室内空气流通';
    }
    if (q.includes('头痛')) {
      return '头痛注意事项：\n1. 保证充足睡眠和休息\n2. 避免过度用眼\n3. 减少压力和焦虑\n4. 避免噪音和强光\n5. 适当按摩太阳穴\n\n若头痛剧烈或持续，请及时就医。';
    }
    if (q.includes('饮食') || q.includes('健康')) {
      return '健康饮食习惯：\n1. 规律进餐，不暴饮暴食\n2. 多吃蔬菜水果\n3. 少吃油腻、辛辣食物\n4. 控制糖和盐的摄入\n5. 每天喝足够的水（1500-2000ml）\n6. 适当补充蛋白质';
    }
    return '感谢您的提问。建议您：\n1. 保持良好的生活习惯\n2. 规律作息，适当运动\n3. 如有不适，请及时就医\n\n您还可以咨询：头疼怎么办、失眠怎么办、如何健康饮食等具体问题。';
  },

  formatTime(date) {
    const hour = date.getHours().toString().padStart(2, '0');
    const minute = date.getMinutes().toString().padStart(2, '0');
    return `${hour}:${minute}`;
  },

  scrollToBottom() {
    setTimeout(() => {
      wx.pageScrollTo({ scrollTop: 99999, duration: 300 });
    }, 100);
  },

  clearChat() {
    wx.showModal({
      title: '提示',
      content: '确定要清空聊天记录吗？',
      success: (res) => {
        if (res.confirm) {
          this.setData({ messages: [] });
          wx.removeStorageSync('chatHistory');
        }
      }
    });
  },

  goBack() {
    wx.navigateBack();
  }
});
