import requests
import json

# 测试登录API
def test_login():
    # 测试正确的登录
    print("测试正确的登录...")
    url = "http://localhost:9090/user/login"
    headers = {"Content-Type": "application/json"}
    data = {
        "account": "admin",
        "password": "123456"
    }
    
    response = requests.post(url, headers=headers, json=data)
    print(f"响应状态码: {response.status_code}")
    print(f"响应内容: {response.json()}")

if __name__ == "__main__":
    test_login()
