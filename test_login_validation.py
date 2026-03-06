import requests

url = 'http://localhost:9090/user/login'
headers = {'Content-Type': 'application/json'}

# 测试缺少密码的情况
data1 = {
    'account': '123456789'
    # 缺少 password
}

response1 = requests.post(url, headers=headers, json=data1)
print(f"测试缺少密码:")
print(f"Status code: {response1.status_code}")
print(f"Response: {response1.json()}")
print()

# 测试缺少账号的情况
data2 = {
    'password': 'admin123'
    # 缺少 account
}

response2 = requests.post(url, headers=headers, json=data2)
print(f"测试缺少账号:")
print(f"Status code: {response2.status_code}")
print(f"Response: {response2.json()}")
print()

# 测试账号为空的情况
data3 = {
    'account': '',
    'password': 'admin123'
}

response3 = requests.post(url, headers=headers, json=data3)
print(f"测试账号为空:")
print(f"Status code: {response3.status_code}")
print(f"Response: {response3.json()}")
print()

# 测试密码为空的情况
data4 = {
    'account': '123456789',
    'password': ''
}

response4 = requests.post(url, headers=headers, json=data4)
print(f"测试密码为空:")
print(f"Status code: {response4.status_code}")
print(f"Response: {response4.json()}")
