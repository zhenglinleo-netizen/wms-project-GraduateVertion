// 直接测试后端登录接口
const axios = require('axios');

// 测试登录请求
async function testLogin() {
  try {
    console.log('开始测试后端登录接口...');
    
    const response = await axios.post('http://localhost:9090/user/login', {
      account: 'admin',
      password: '123456'
    }, {
      headers: {
        'Content-Type': 'application/json'
      }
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
