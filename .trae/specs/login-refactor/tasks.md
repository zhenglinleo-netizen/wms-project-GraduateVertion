# 登录系统重构 - 实现计划

## [x] Task 1: 移除前端登录表单中的验证码输入字段
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 修改Login.vue文件，移除验证码输入字段
  - 更新登录表单验证规则，移除验证码验证逻辑
  - 调整表单布局，确保移除验证码后布局正常
- **Acceptance Criteria Addressed**: AC-1
- **Test Requirements**:
  - `human-judgment` TR-1.1: 登录表单中不存在验证码输入字段
  - `programmatic` TR-1.2: 登录表单验证规则中不包含验证码验证逻辑
- **Notes**: 确保移除验证码字段后，表单提交逻辑仍然正常工作

## [x] Task 2: 移除前端API调用中的验证码参数
- **Priority**: P0
- **Depends On**: Task 1
- **Description**: 
  - 修改api/user.js文件中的login函数，移除captcha参数
  - 确保登录请求不再发送验证码参数
- **Acceptance Criteria Addressed**: AC-2, AC-3
- **Test Requirements**:
  - `programmatic` TR-2.1: 登录请求中不包含captcha参数
  - `programmatic` TR-2.2: 登录请求能够正常发送和处理
- **Notes**: 确保API调用格式正确，不影响其他功能

## [x] Task 3: 移除前端store中的验证码相关逻辑
- **Priority**: P0
- **Depends On**: Task 2
- **Description**: 
  - 修改stores/user.js文件，移除验证码相关的状态和逻辑
  - 确保loginUser方法不再处理验证码参数
- **Acceptance Criteria Addressed**: AC-4
- **Test Requirements**:
  - `human-judgment` TR-3.1: stores/user.js文件中不存在验证码相关逻辑
  - `programmatic` TR-3.2: loginUser方法能够正常调用登录API
- **Notes**: 确保store中的其他功能不受影响

## [x] Task 4: 移除后端LoginDTO中的验证码字段
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 修改LoginDTO.java文件，移除captcha字段
  - 确保登录请求参数验证逻辑正常
- **Acceptance Criteria Addressed**: AC-4
- **Test Requirements**:
  - `human-judgment` TR-4.1: LoginDTO.java文件中不存在captcha字段
  - `programmatic` TR-4.2: 登录请求参数验证正常
- **Notes**: 确保其他DTO字段不受影响

## [x] Task 5: 移除后端UserServiceImpl中的验证码验证逻辑
- **Priority**: P0
- **Depends On**: Task 4
- **Description**: 
  - 修改UserServiceImpl.java文件，移除验证码验证相关的方法和逻辑
  - 确保登录方法不再处理验证码验证
- **Acceptance Criteria Addressed**: AC-4
- **Test Requirements**:
  - `human-judgment` TR-5.1: UserServiceImpl.java文件中不存在验证码验证相关逻辑
  - `programmatic` TR-5.2: 登录方法能够正常处理登录请求
- **Notes**: 确保其他用户服务功能不受影响

## [x] Task 6: 测试登录功能
- **Priority**: P0
- **Depends On**: Task 1, Task 2, Task 3, Task 4, Task 5
- **Description**: 
  - 测试正确输入手机号/邮箱和密码的登录情况
  - 测试错误输入的登录情况
  - 确保登录功能正常工作，无验证码干扰
- **Acceptance Criteria Addressed**: AC-2, AC-3
- **Test Requirements**:
  - `programmatic` TR-6.1: 正确输入时登录成功
  - `programmatic` TR-6.2: 错误输入时显示错误提示
  - `human-judgment` TR-6.3: 登录流程简化，无验证码步骤
- **Notes**: 测试时使用不同的登录方式（手机号和邮箱）