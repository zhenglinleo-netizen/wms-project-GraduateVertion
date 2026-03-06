# 登录验证码功能修复 - 实现计划

## [ ] 任务 1：修复前端验证码验证规则
- **优先级**：P0
- **依赖**：None
- **描述**：
  - 修改Login.vue中的loginRules，将验证码字段的验证规则改为条件验证
  - 只有当showCaptcha为true时才验证验证码字段
- **验收标准**：AC-1, AC-2
- **测试需求**：
  - `programmatic` TR-1.1：密码正确时无需验证码即可登录
  - `programmatic` TR-1.2：密码错误三次后显示验证码输入框
- **Notes**：确保验证码验证规则的条件判断正确

## [ ] 任务 2：修复后端验证码验证逻辑
- **优先级**：P0
- **依赖**：任务 1
- **描述**：
  - 修改UserServiceImpl中的validateCaptcha方法，正确从session中获取验证码进行验证
  - 确保login方法在验证验证码时能够正确获取session
- **验收标准**：AC-3, AC-4
- **测试需求**：
  - `programmatic` TR-2.1：验证码验证正确时登录成功
  - `programmatic` TR-2.2：验证码验证错误时提示错误信息
- **Notes**：需要修改login方法的参数，添加HttpServletRequest参数以获取session

## [ ] 任务 3：修改UserController的login方法
- **优先级**：P0
- **依赖**：任务 2
- **描述**：
  - 修改UserController中的login方法，添加HttpServletRequest参数
  - 将HttpServletRequest参数传递给UserService的login方法
- **验收标准**：AC-3, AC-4
- **测试需求**：
  - `programmatic` TR-3.1：登录接口能够正确处理验证码验证
  - `programmatic` TR-3.2：验证码验证错误时返回正确的错误信息
- **Notes**：确保参数传递正确

## [ ] 任务 4：修改UserService接口
- **优先级**：P0
- **依赖**：任务 2
- **描述**：
  - 修改UserService接口中的login方法，添加HttpServletRequest参数
- **验收标准**：AC-3, AC-4
- **测试需求**：
  - `programmatic` TR-4.1：UserService接口能够正确接收HttpServletRequest参数
- **Notes**：确保接口修改与实现一致

## [ ] 任务 5：测试和调试
- **优先级**：P1
- **依赖**：所有任务
- **描述**：
  - 测试各种登录场景
  - 调试可能的问题
  - 优化用户体验
- **验收标准**：所有AC
- **测试需求**：
  - `programmatic` TR-5.1：所有登录场景都能正常工作
  - `human-judgment` TR-5.2：登录界面美观，用户体验良好
- **Notes**：测试密码正确、密码错误、验证码正确、验证码错误等场景