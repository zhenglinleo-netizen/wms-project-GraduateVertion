import requests

# 测试添加辅料到采购车的功能
def test_add_to_cart():
    # 登录获取token
    login_url = 'http://localhost:8080/api/auth/login'
    login_data = {
        'username': 'purchaser',
        'password': '123456'
    }
    
    login_response = requests.post(login_url, json=login_data)
    if login_response.status_code != 200:
        print(f"登录失败: {login_response.text}")
        return
    
    token = login_response.json().get('data', {}).get('token')
    if not token:
        print("获取token失败")
        return
    
    headers = {
        'Authorization': f'Bearer {token}',
        'Content-Type': 'application/json'
    }
    
    # 获取活跃采购车
    cart_url = 'http://localhost:8080/api/purchase-cart/active'
    cart_response = requests.get(cart_url, headers=headers)
    if cart_response.status_code != 200:
        print(f"获取采购车失败: {cart_response.text}")
        return
    
    cart_id = cart_response.json().get('data', {}).get('id')
    if not cart_id:
        print("获取采购车ID失败")
        return
    
    print(f"获取到采购车ID: {cart_id}")
    
    # 测试添加辅料到采购车
    add_item_url = 'http://localhost:8080/api/purchase-cart/item'
    add_item_data = {
        'cartId': cart_id,
        'productId': 1,  # 假设辅料ID为1
        'quantity': 5,
        'unitPrice': 10.0
    }
    
    add_item_response = requests.post(add_item_url, json=add_item_data, headers=headers)
    if add_item_response.status_code == 200:
        print("添加辅料到采购车成功！")
        print(f"响应: {add_item_response.json()}")
    else:
        print(f"添加辅料到采购车失败: {add_item_response.text}")

if __name__ == '__main__':
    test_add_to_cart()