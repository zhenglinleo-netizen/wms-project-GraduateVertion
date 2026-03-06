# 任务清单：密码加密功能实现

## 任务列表

- [x] 任务 1: 添加 BCrypt 密码加密工具类
  - [x] 子任务 1.1: 创建 PasswordUtil 工具类，包含 BCrypt 加密和验证方法

- [x] 任务 2: 修改 UserServiceImpl 登录方法
  - [x] 子任务 2.1: 引入 PasswordUtil
  - [x] 子任务 2.2: 修改 login 方法，使用 BCrypt 验证密码

- [x] 任务 3: 修改 UserServiceImpl 注册方法
  - [x] 子任务 3.1: 修改 register 方法，注册时对密码进行 BCrypt 加密

- [x] 任务 4: 修改 UserServiceImpl 密码修改方法
  - [x] 子任务 4.1: 修改 changePassword 方法，验证和存储都使用 BCrypt

- [ ] 任务 5: 数据库密码迁移
  - [ ] 子任务 5.1: 提供 SQL 脚本将现有明文密码转换为 BCrypt 加密格式（可选/测试用）

## 任务依赖关系
- [任务 1] 是基础，其他任务依赖它
- [任务 2], [任务 3], [任务 4] 可以并行执行
- [任务 5] 独立于代码修改
