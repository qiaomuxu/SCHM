const api = require('../../utils/api.js');

Page({
  data: {
    today: '',
    stepCount: 0,
    stepGoal: 10000,
    stepProgress: 0,
    height: 0,
    weight: 0,
    bmi: 0,
    bmiStatus: '',
    bmiColor: '',
    bmiPosition: 0,
    exerciseSuggestion: '',
    healthTips: []
  },

  onLoad() {
    const now = new Date();
    const today = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`;
    this.setData({ today });
    this.loadUserInfo();
    this.getWechatSteps();
  },

  onShow() {
    this.loadUserInfo();
  },

  loadUserInfo() {
    api.getUserInfo().then(userInfo => {
      if (userInfo && userInfo.height && userInfo.weight) {
        const height = userInfo.height;
        const weight = userInfo.weight;
        this.setData({ height, weight });
        this.calculateBMI(height, weight);
      } else {
        this.setData({
          height: 0, weight: 0, bmi: '--',
          bmiStatus: '未填写', bmiColor: '#ccc', bmiPosition: 50,
          exerciseSuggestion: '请先在"个人中心"完善身高体重信息，以便获取准确的健康评估。',
          healthTips: ['完善个人信息后可查看BMI分析', '建议每天保持8000-10000步的运动量']
        });
      }
    }).catch(err => {
      console.error('Get user info failed:', err);
      this.setData({
        height: 0, weight: 0, bmi: '--',
        bmiStatus: '未填写', bmiColor: '#ccc', bmiPosition: 50,
        exerciseSuggestion: '无法获取个人信息，请检查网络连接。',
        healthTips: ['完善个人信息后可查看BMI分析']
      });
    });
  },

  getWechatSteps() {
    wx.getWeRunData({
      success: res => {
        const stepInfo = res.stepInfo;
        if (stepInfo && stepInfo.length > 0) {
          const todayStep = stepInfo[stepInfo.length - 1].step;
          this.setData({ stepCount: todayStep });
          this.calculateStepProgress(todayStep);
        }
      },
      fail: err => {
        console.error('Get step failed:', err);
        this.setData({ stepCount: 0 });
        this.calculateStepProgress(0);
      }
    });
  },

  calculateStepProgress(steps) {
    const goal = this.data.stepGoal;
    const progress = Math.min(Math.round((steps / goal) * 100), 100);
    this.setData({ stepProgress: progress });
  },

  calculateBMI(height, weight) {
    if (!height || !weight) return;
    const heightM = height / 100;
    const bmiNum = weight / (heightM * heightM);
    const bmi = bmiNum.toFixed(1);
    let status = '';
    let color = '';
    let position = 0;
    let suggestion = '';

    if (bmiNum < 18.5) {
      status = '偏瘦';
      color = '#5adbcf';
      position = 10;
      suggestion = '您的体重偏低，建议适当增加营养摄入，保持均衡饮食。可以适当进行力量训练来增强体质。';
    } else if (bmiNum < 24) {
      status = '正常';
      color = '#4ade80';
      position = 35;
      suggestion = '您的体重在正常范围内，建议保持当前的饮食习惯和运动习惯。每天保持8000-10000步的运动量。';
    } else if (bmiNum < 28) {
      status = '偏胖';
      color = '#fbbf24';
      position = 65;
      suggestion = '您的体重偏重，建议适当控制饮食，减少高热量食物摄入。每天坚持有氧运动，如快走、慢跑等。';
    } else {
      status = '肥胖';
      color = '#f87171';
      position = 90;
      suggestion = '您的体重超出正常范围，建议咨询医生或营养师制定科学的减重计划。适当增加运动量，注意饮食控制。';
    }

    const tips = [
      `身高 ${height}cm | 体重 ${weight}kg`,
      `BMI ${bmi} (${status})`,
      `每日建议步数: ${bmiNum < 24 ? '8000-10000步' : '10000步以上'}`,
      `保持规律作息，早睡早起有助于维持健康体重`
    ];

    this.setData({
      bmi,
      bmiStatus: status,
      bmiColor: color,
      bmiPosition: position,
      exerciseSuggestion: suggestion,
      healthTips: tips
    });
  },

  goBack() {
    wx.navigateBack();
  }
});