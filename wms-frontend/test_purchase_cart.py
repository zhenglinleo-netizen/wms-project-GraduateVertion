import requests

# 测试添加辅料到采购车的功能
def test_add_to_cart():
    # 登录获取token
    login_url = 'http://localhost:9090/user/login'
    login_data = {
        'account': '13813813818',
        'password': '12345'
    }
    
    login_response = requests.post(login_url, json=login_data)
    print(f"登录响应状态码: {login_response.status_code}")
    print(f"登录响应内容: {login_response.text}")
    if login_response.status_code != 200:
        print(f"登录失败: {login_response.text}")
        return
    
    login_json = login_response.json()
    print(f"登录响应JSON: {login_json}")
    token = login_json.get('data', {}).get('token')
    if not token:
        print("获取token失败")
        return
    
    headers = {
        'Authorization': f'Bearer {token}',
        'Content-Type': 'application/json'
    }
    
    # 获取活跃采购车
    cart_url = 'http://localhost:9090/api/purchase-cart/active'
    cart_response = requests.get(cart_url, headers=headers, params={'userId': 1})
    if cart_response.status_code != 200:
        print(f"获取采购车失败: {cart_response.text}")
        return
    
    cart_id = cart_response.json().get('data', {}).get('id')
    if not cart_id:
        print("获取采购车ID失败")
        return
    
    print(f"获取到采购车ID: {cart_id}")
    
    # 测试添加辅料到采购车
    add_item_url = 'http://localhost:9090/api/purchase-cart/item'
    add_item_data = {
        'cartId': cart_id,
        'productId': 1,  # 假设辅料ID为1
        'quantity': 5,
        'unitPrice': 10.0
    }
    
    add_item_response = requests.post(add_item_url, headers=headers, params=add_item_data)
    if add_item_response.status_code == 200:
        print("添加辅料到采购车成功！")
        print(f"响应: {add_item_response.json()}")
    else:
        print(f"添加辅料到采购车失败: {add_item_response.text}")
    
    # 测试获取采购车项目
    get_items_url = 'http://localhost:9090/api/purchase-cart/items'
    get_items_response = requests.get(get_items_url, headers=headers, params={'cartId': cart_id})
    if get_items_response.status_code == 200:
        print("获取采购车项目成功！")
        items = get_items_response.json().get('data', [])
        print(f"采购车项目数量: {len(items)}")
        for item in items:
            print(f"项目ID: {item.get('id')}, 辅料名称: {item.get('materialName')}, 数量: {item.get('quantity')}")
    else:
        print(f"获取采购车项目失败: {get_items_response.text}")

if __name__ == '__main__':
    test_add_to_cart()