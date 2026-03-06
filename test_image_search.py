from playwright.sync_api import sync_playwright
import time

with sync_playwright() as p:
    browser = p.chromium.launch(headless=False)  # 非无头模式以便观察
    page = browser.new_page()
    
    # 导航到智能辅料库页面
    page.goto('http://localhost:8081/#/material-library')
    
    # 等待页面加载完成
    page.wait_for_load_state('networkidle')
    
    # 截取初始页面截图
    page.screenshot(path='initial_page.png')
    print('初始页面截图已保存')
    
    # 等待3秒让页面完全加载
    time.sleep(3)
    
    # 点击图片搜索按钮
    try:
        # 查找图片搜索按钮
        search_button = page.locator('text=图片搜索')
        search_button.wait_for()
        print('找到图片搜索按钮')
        
        # 点击按钮
        search_button.click()
        print('点击了图片搜索按钮')
        
        # 等待弹窗出现
        page.wait_for_selector('.el-dialog__title', timeout=10000)
        print('图片搜索弹窗已出现')
        
        # 截取弹窗截图
        page.screenshot(path='image_search_dialog.png')
        print('图片搜索弹窗截图已保存')
        
        # 打印控制台日志
        print('\n=== 浏览器控制台日志 ===')
        page.on('console', lambda msg: print(f'Console: {msg.text()}'))
        
        # 等待5秒观察控制台
        time.sleep(5)
        
    except Exception as e:
        print(f'Error: {e}')
        # 截取错误时的页面
        page.screenshot(path='error_page.png')
    
    # 关闭浏览器
    browser.close()
    print('测试完成')
