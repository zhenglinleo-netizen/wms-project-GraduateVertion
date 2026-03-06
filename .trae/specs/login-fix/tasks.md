# 登录功能参数验证失败问题分析与修复 - 实现计划

## [x] Task 1: 修复前端验证码验证规则
- **Priority**: P0
- **Depends On**: None
- **Description**: 修改前端Login.vue中的loginRules，使验证码只在showCaptcha为true时才必填
- **Acceptance Criteria Addressed**: AC-1, AC-2
- **Test Requirements**:
  - `programmatic` TR-1.1: 首次登录时，输入正确的手机号和密码，无需验证码即可登录
  - `programmatic` TR-1.2: 连续输错密码三次后，登录时必须输入验证码
- **Notes**: 需要修改loginRules中的captcha规则，使用函数形式的required验证

## [x] Task 2: 修复前端获取验证码逻辑
- **Priority**: P0
- **Depends On**: Task 1
- **Description**: 修改前端获取验证码的逻辑，在请求时传递account参数
- **Acceptance Criteria Addressed**: AC-2, AC-3
- **Test Requirements**:
  - `programmatic` TR-2.1: 获取验证码时，请求URL中包含account参数
  - `programmatic` TR-2.2: 连续输错密码三次后，输入正确的验证码能成功登录
- **Notes**: 需要修改refreshCaptcha函数，在请求验证码时传递当前输入的account

## [x] Task 3: 修复后端验证码验证逻辑
- **Priority**: P0
- **Depends On**: Task 2
- **Description**: 确保后端validateCaptcha方法能正确处理验证码验证，特别是当captcha为空时的情况
- **Acceptance Criteria Addressed**: AC-1, AC-2, AC-3
- **Test Requirements**:
  - `programmatic` TR-3.1: 首次登录时，即使不传递captcha参数也能成功登录
  - `programmatic` TR-3.2: 连续输错密码三次后，必须传递正确的captcha参数才能登录
- **Notes**: 需要修改validateCaptcha方法，确保在captcha为null或空时能正确处理

## [x] Task 4: 测试登录功能
- **Priority**: P1
- **Depends On**: Task 1, Task 2, Task 3
- **Description**: 测试登录功能的各种场景，包括首次登录、连续输错密码、验证码验证等
- **Acceptance Criteria Addressed**: AC-1, AC-2, AC-3, AC-4, AC-5
- **Test Requirements**:
  - `programmatic` TR-4.1: 测试首次正确登录
  - `programmatic` TR-4.2: 测试连续输错密码三次后登录
  - `programmatic` TR-4.3: 测试验证码验证失败的情况
  - `programmatic` TR-4.4: 测试用户不存在的情况
  - `programmatic` TR-4.5: 测试密码错误的情况
- **Notes**: 需要使用不同的测试场景验证登录功能的正确性