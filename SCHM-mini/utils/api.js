const API_BASE_URL = 'https://your-domain.com/api';

const request = (url, method = 'GET', data = null, needAuth = false) => {
  return new Promise((resolve, reject) => {
    const header = {
      'Content-Type': 'application/json'
    };

    if (needAuth) {
      const token = wx.getStorageSync('token');
      if (token) {
        header['Authorization'] = 'Bearer ' + token;
      }/*  */
    }

    wx.request({
      url: API_BASE_URL + url,
      method: method,
      data: data,
      header: header,
      success: (res) => {
        if (res.data.code === 200) {
          resolve(res.data.data);
        } else {
          wx.showToast({
            title: res.data.message || '请求失败',
            icon: 'none'
          });
          reject(res.data);
        }
      },
      fail: (err) => {
        wx.showToast({
          title: '网络请求失败',
          icon: 'none'
        });
        reject(err);
      }
    });
  });
};

// 将相对路径图片URL转为完整URL
function getImageUrl(path) {
  if (!path) return '';
  if (path.startsWith('http://') || path.startsWith('https://')) return path;
  // 兼容旧路径 /uploads/xxx → /api/upload/file/xxx
  const apiPath = path.replace('/uploads/', '/api/upload/file/');
  const base = API_BASE_URL.replace('/api', '');
  return base + (apiPath.startsWith('/') ? apiPath : '/' + apiPath);
}

// 图片本地缓存，避免重复下载
const imgCache = {};

// 预加载图片：通过 wx.downloadFile 下载到本地临时路径，
// 然后在 <image> 中使用本地路径，解决手机上图片加载不可靠的问题
function preloadImage(remoteUrl) {
  return new Promise((resolve) => {
    if (!remoteUrl) { resolve(''); return; }
    // 已经是本地临时文件，直接使用
    if (remoteUrl.startsWith('http://tmp') || remoteUrl.startsWith('wxfile://') || remoteUrl.startsWith('https://tmp')) {
      resolve(remoteUrl); return;
    }
    // 检查缓存
    if (imgCache[remoteUrl]) {
      resolve(imgCache[remoteUrl]);
      return;
    }
    console.log('开始下载图片:', remoteUrl);
    wx.downloadFile({
      url: remoteUrl,
      success: (res) => {
        console.log('图片下载成功:', res.tempFilePath);
        imgCache[remoteUrl] = res.tempFilePath;
        resolve(res.tempFilePath);
      },
      fail: (err) => {
        console.error('图片下载失败，回退原URL:', remoteUrl, err);
        // 回退到原始URL（可能是小程序框架直接加载）
        resolve(remoteUrl);
      }
    });
  });
}

module.exports = {
  API_BASE_URL,
  getImageUrl,
  preloadImage,
  request,
  login: (data) => request('/auth/login', 'POST', data),
  wechatLogin: (data) => request('/auth/wechat/login', 'POST', data),
  register: (data) => request('/auth/register', 'POST', data),
  getDepartments: () => request('/departments', 'GET', null, false),
  getAllDoctors: () => request('/doctors', 'GET', null, false),
  getDoctors: (departmentId) => request('/doctors/department/' + departmentId, 'GET', null, false),
  getSchedules: (doctorId, date) => request('/schedules/doctor/' + doctorId + '?date=' + date, 'GET', null, false),
  createAppointment: (data) => request('/appointments', 'POST', data, true),
  getMyAppointments: () => request('/appointments/student', 'GET', null, true),
  cancelAppointment: (id) => request('/appointments/' + id + '/cancel', 'PUT', null, true),
  getNews: () => request('/news', 'GET', null, false),
  getNewsDetail: (id) => request('/news/' + id, 'GET', null, false),
  chat: (message) => request('/chat', 'POST', { message: message }, true),
  getUserInfo: () => request('/auth/userinfo', 'GET', null, true),
  updateUserInfo: (data) => request('/auth/userinfo', 'PUT', data, true),
  submitFeedback: (data) => request('/feedback', 'POST', data, true),
  getMedicalRecords: () => request('/medical-records/student', 'GET', null, true),
  getMedicalRecord: (id) => request('/medical-records/' + id, 'GET', null, true)
};
