# 检查清单：密码加密实现

## 检查项

- [x] 密码工具类已创建
  - [x] PasswordUtil 类包含 encrypt 方法
  - [x] PasswordUtil 类包含 verifyPassword 方法

- [x] 登录方法已修改
  - [x] 使用 BCrypt 验证密码
  - [x] 兼容旧明文密码

- [x] 注册方法已修改
  - [x] 注册时密码已加密存储

- [x] 密码修改方法已修改
  - [x] 原密码验证使用 BCrypt
  - [x] 新密码加密后存储

- [x] saveUser 方法已修改
  - [x] 管理员添加用户时密码加密存储
