import requests
import json

# 测试登录请求
print("开始测试后端登录接口...")

url = "http://localhost:9090/user/login"
headers = {
    "Content-Type": "application/json"
}
data = {
    "account": "admin",
    "password": "123456"
}

try:
    response = requests.post(url, headers=headers, data=json.dumps(data))
    print(f"状态码: {response.status_code}")
    print(f"响应: {response.json()}")
except Exception as e:
    print(f"错误: {e}")
