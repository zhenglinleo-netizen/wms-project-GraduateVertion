// 模拟前端的请求逻辑
const axios = require('axios');

// 创建axios实例，模拟前端的request.js
const service = axios.create({
  baseURL: 'http://localhost:8084/api', // 前端服务地址 + /api
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
});

// 测试登录请求
async function testLogin() {
  try {
    console.log('开始测试登录...');
    
    const response = await service.post('/user/login', {
      account: 'admin',
      password: '123456'
    });
    
    console.log('登录响应:', response.data);
    console.log('状态码:', response.status);
    
  } catch (error) {
    console.error('登录失败:', error.message);
    if (error.response) {
      console.error('响应状态码:', error.response.status);
      console.error('响应数据:', error.response.data);
    }
  }
}

testLogin();
