from playwright.sync_api import sync_playwright

with sync_playwright() as p:
    browser = p.chromium.launch(headless=False)
    page = browser.new_page()
    
    # 导航到登录页面
    page.goto('http://localhost:8081')
    page.wait_for_load_state('networkidle')
    
    # 输入手机号和密码
    page.fill('input[placeholder="手机号或邮箱"]', '123456789')
    page.fill('input[placeholder="密码"]', 'admin123')
    
    # 点击登录按钮
    page.click('button:has-text("登录")')
    
    # 等待登录结果
    page.wait_for_load_state('networkidle')
    
    # 检查是否登录成功（跳转到dashboard页面）
    current_url = page.url
    if '/dashboard' in current_url:
        print('登录成功！')
    else:
        # 检查是否有错误提示
        error_message = page.locator('.el-message__content').text_content()
        if error_message:
            print(f'登录失败，错误信息：{error_message}')
        else:
            print('登录失败，未找到错误信息')
    
    # 截图保存
    page.screenshot(path='login_result.png', full_page=True)
    
    browser.close()