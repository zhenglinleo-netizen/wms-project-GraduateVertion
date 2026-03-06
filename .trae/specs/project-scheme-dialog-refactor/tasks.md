# 项目方案对话框重构 - 实现计划

## [x] Task 1: 修复 ProjectSchemeDialog 组件的导入问题
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 确保 ProjectSchemeDialog 组件可以在不同文件中正确导入
  - 使用相对路径导入组件，避免 `@` 别名可能带来的问题
- **Acceptance Criteria Addressed**: AC-4
- **Test Requirements**:
  - `programmatic` TR-1.1: 组件在 MainLayout.vue 中导入成功，无错误
  - `programmatic` TR-1.2: 组件在 MaterialLibrary.vue 中导入成功，无错误
- **Notes**: 已创建组件文件，需要确保导入路径正确

## [x] Task 2: 修复 ProjectSchemeDialog 组件中的警告
- **Priority**: P1
- **Depends On**: Task 1
- **Description**: 
  - 移除组件中不必要的 `defineProps` 和 `defineEmits` 导入
  - 确保组件代码符合 Vue 3 的最佳实践
- **Acceptance Criteria Addressed**: AC-1
- **Test Requirements**:
  - `programmatic` TR-2.1: 组件无编译警告
  - `human-judgment` TR-2.2: 组件代码结构清晰，符合最佳实践
- **Notes**: Vue 3 中 `defineProps` 和 `defineEmits` 是编译器宏，不需要显式导入

## [x] Task 3: 验证辅料卡片使用新组件
- **Priority**: P0
- **Depends On**: Task 1
- **Description**: 
  - 确保辅料卡片中的购物车图标点击后显示新的 ProjectSchemeDialog 组件
  - 验证功能是否正常，包括项目选择、方案选择和添加辅料
- **Acceptance Criteria Addressed**: AC-2
- **Test Requirements**:
  - `human-judgment` TR-3.1: 辅料卡片中购物车图标点击后显示对话框
  - `human-judgment` TR-3.2: 对话框功能正常，可选择项目和方案
  - `human-judgment` TR-3.3: 辅料成功添加到选择的项目方案
- **Notes**: 验证时需要测试多个项目和方案的情况

## [x] Task 4: 验证辅料详情使用新组件
- **Priority**: P0
- **Depends On**: Task 1
- **Description**: 
  - 确保辅料详情中的"加入项目方案"按钮点击后显示新的 ProjectSchemeDialog 组件
  - 验证功能是否正常，包括项目选择、方案选择和添加辅料
- **Acceptance Criteria Addressed**: AC-3
- **Test Requirements**:
  - `human-judgment` TR-4.1: 辅料详情中"加入项目方案"按钮点击后显示对话框
  - `human-judgment` TR-4.2: 对话框功能正常，可选择项目和方案
  - `human-judgment` TR-4.3: 辅料成功添加到选择的项目方案
- **Notes**: 验证时需要测试多个项目和方案的情况

## [x] Task 5: 验证整体功能
- **Priority**: P0
- **Depends On**: Task 3, Task 4
- **Description**: 
  - 验证整个系统的功能是否正常
  - 确保修复不会影响其他功能
- **Acceptance Criteria Addressed**: AC-1, AC-2, AC-3, AC-4
- **Test Requirements**:
  - `human-judgment` TR-5.1: 系统可以正常进入，无错误
  - `human-judgment` TR-5.2: 其他功能正常运行
  - `human-judgment` TR-5.3: 代码结构清晰，无重复代码
- **Notes**: 测试时应确保所有功能都能正常使用