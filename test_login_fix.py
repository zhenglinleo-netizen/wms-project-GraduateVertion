import requests

url = 'http://localhost:9090/user/login'
headers = {'Content-Type': 'application/json'}
data = {
    'account': '123456789',
    'password': 'admin123'
}

response = requests.post(url, headers=headers, json=data)
print(f"Status code: {response.status_code}")
print(f"Response: {response.json()}")
