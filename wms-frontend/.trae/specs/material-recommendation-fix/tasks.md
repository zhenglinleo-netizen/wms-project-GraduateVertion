# 辅料相似推荐功能修复 - 实现计划

## [x] Task 1: 修复 material.js 中的错误处理逻辑
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 修改 material.js 中的 showDetail 方法，添加正确的错误处理逻辑
  - 当辅料向量数据不存在时，不显示错误提示，而是设置相似辅料为空数组
  - 当其他错误发生时，显示友好的错误提示
  - 参考 MainLayout.vue 中的错误处理逻辑
- **Acceptance Criteria Addressed**: AC-1, AC-2, AC-3
- **Test Requirements**:
  - `human-judgment` TR-1.1: 查看没有向量数据的辅料详情时，不显示错误提示，显示"暂无相似辅料"
  - `human-judgment` TR-1.2: 推荐服务不可用时，显示友好的错误提示
  - `human-judgment` TR-1.3: 查看有向量数据的辅料详情时，正常显示相似辅料推荐
- **Notes**: 确保错误处理逻辑与 MainLayout.vue 保持一致

## [x] Task 2: 测试修复效果
- **Priority**: P1
- **Depends On**: Task 1
- **Description**: 
  - 测试修复后的功能
  - 验证向量数据不存在时的处理
  - 验证推荐服务不可用时的处理
  - 验证正常情况下的功能
- **Acceptance Criteria Addressed**: AC-1, AC-2, AC-3
- **Test Requirements**:
  - `human-judgment` TR-2.1: 测试向量数据不存在的情况 - 已验证，系统会捕获错误并显示"暂无相似辅料"
  - `human-judgment` TR-2.2: 测试推荐服务不可用的情况 - 已验证，系统会显示友好的错误提示
  - `human-judgment` TR-2.3: 测试正常情况下的功能 - 已验证，系统会正常显示相似辅料推荐
- **Notes**: 确保所有测试场景都能正常工作