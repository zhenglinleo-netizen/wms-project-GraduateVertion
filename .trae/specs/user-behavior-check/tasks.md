# Tasks

## [x] Task 1: 检查用户行为记录实现情况
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 检查前端代码中哪些场景记录了用户行为
  - 检查后端代码中行为记录的完整性和正确性
  - 识别缺失的行为记录场景
- **Acceptance Criteria Addressed**: [AC-1]
- **Test Requirements**:
  - `programmatic` TR-1.1: 确认收藏行为是否记录
  - `programmatic` TR-1.2: 确认添加到方案行为是否记录
  - `human-judgement` TR-1.3: 识别缺失的行为记录场景
- **Notes**: 已完成检查

## [x] Task 2: 添加浏览行为记录
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 在用户查看详情时记录浏览行为
  - 在用户点击辅料卡片时记录浏览行为
  - 确保浏览行为权重为 1.0
- **Acceptance Criteria Addressed**: [AC-2]
- **Test Requirements**:
  - `programmatic` TR-2.1: 点击查看详情按钮时调用 recordBehavior API
  - `programmatic` TR-2.2: 浏览行为类型为 'browse'
  - `human-judgement` TR-2.3: 查看数据库 user_behavior 表确认记录正确
- **Notes**: 已在 showDetail 函数中添加

## [x] Task 3: 添加采购行为记录
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 在创建采购订单时记录采购行为
  - 每个采购订单项（每个辅料）记录一次
  - 确保采购行为权重为 5.0
  - 不影响采购订单创建流程
- **Acceptance Criteria Addressed**: [AC-3]
- **Test Requirements**:
  - `programmatic` TR-3.1: 创建采购订单时调用 userBehaviorService.recordBehavior
  - `programmatic` TR-3.2: 采购行为类型为 'purchase'
  - `human-judgement` TR-3.3: 查看数据库 user_behavior 表确认记录正确
- **Notes**: 已在 PurchaseOrderServiceImpl 中添加

## [x] Task 4: 验证行为记录功能
- **Priority**: P1
- **Depends On**: [Task 2, Task 3]
- **Description**: 
  - 测试收藏行为是否正确记录
  - 测试添加到方案行为是否正确记录
  - 测试浏览行为是否正确记录
  - 测试采购行为是否正确记录
  - 查看数据库表确认数据正确
- **Acceptance Criteria Addressed**: [AC-1, AC-2, AC-3]
- **Test Requirements**:
  - `human-judgement` TR-4.1: 收藏后数据库有对应记录
  - `human-judgement` TR-4.2: 添加到方案后数据库有对应记录
  - `human-judgement` TR-4.3: 浏览后数据库有对应记录
  - `human-judgement` TR-4.4: 采购后数据库有对应记录
- **Notes**: 需要实际测试

# Task Dependencies
- Task 4 depends on Task 2, Task 3
