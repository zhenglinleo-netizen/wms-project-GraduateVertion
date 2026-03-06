# 项目选择下拉框显示问题 - 实现计划（V2）

## [x] Task 1: 深入分析项目选择下拉框显示错误的原因
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 分析 MainLayout.vue 中项目选择下拉框的实现
  - 检查 Element Plus el-select 组件的使用方式
  - 检查 selectedProject 变量的绑定和更新逻辑
  - 检查项目列表数据结构和加载过程
- **Acceptance Criteria Addressed**: AC-1
- **Test Requirements**:
  - `human-judgment` TR-1.1: 确认问题原因，分析 Element Plus 组件的使用是否正确
  - `human-judgment` TR-1.2: 检查项目列表数据结构是否正确
- **Notes**: 重点关注 el-select 组件的 v-model 绑定和选项配置，以及 selectedProject 的更新机制

## [x] Task 2: 尝试使用项目 ID 作为下拉框值
- **Priority**: P0
- **Depends On**: Task 1
- **Description**: 
  - 修改项目选择下拉框，使用项目 ID 作为 value 而不是整个项目对象
  - 修改相关代码以适应这种变化
  - 确保方案列表能够正确加载
- **Acceptance Criteria Addressed**: AC-1, AC-2
- **Test Requirements**:
  - `human-judgment` TR-2.1: 验证选择不同项目时下拉框显示正确的项目名称
  - `human-judgment` TR-2.2: 验证选择项目后方案列表显示正确
- **Notes**: 这种方法可以避免对象引用比较的问题

## [x] Task 3: 验证修复效果
- **Priority**: P0
- **Depends On**: Task 2
- **Description**: 
  - 测试项目选择下拉框的显示功能
  - 测试方案列表的加载和显示功能
  - 测试添加辅料到项目方案的完整流程
- **Acceptance Criteria Addressed**: AC-1, AC-2, AC-3
- **Test Requirements**:
  - `human-judgment` TR-3.1: 验证选择多个不同项目时下拉框显示正确
  - `human-judgment` TR-3.2: 验证选择项目后方案列表更新正确
  - `human-judgment` TR-3.3: 验证添加辅料到项目方案的完整流程正常
- **Notes**: 测试时应使用多个项目和方案进行验证