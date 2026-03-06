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
        "password": "admin123"
    }
    
    print(f"请求URL: {url}")
    print(f"请求头: {headers}")
    print(f"请求体: {json.dumps(data)}")
    
    response = requests.post(url, headers=headers, data=json.dumps(data))
    print(f"响应状态码: {response.status_code}")
    print(f"响应头: {dict(response.headers)}")
    print(f"响应内容: {response.text}")
    print()
    
    # 测试错误的密码
    print("测试错误的密码...")
    data = {
        "account": "admin",
        "password": "wrongpassword"
    }
    
    print(f"请求URL: {url}")
    print(f"请求体: {json.dumps(data)}")
    
    response = requests.post(url, headers=headers, data=json.dumps(data))
    print(f"响应状态码: {response.status_code}")
    print(f"响应内容: {response.text}")
    print()
    
    # 测试不存在的用户
    print("测试不存在的用户...")
    data = {
        "account": "nonexistent",
        "password": "admin123"
    }
    
    print(f"请求URL: {url}")
    print(f"请求体: {json.dumps(data)}")
    
    response = requests.post(url, headers=headers, data=json.dumps(data))
    print(f"响应状态码: {response.status_code}")
    print(f"响应内容: {response.text}")

if __name__ == "__main__":
    test_login()
