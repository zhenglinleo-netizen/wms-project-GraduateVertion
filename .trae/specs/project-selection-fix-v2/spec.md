# 项目选择下拉框显示问题 - 产品需求文档（V2）

## Overview
- **Summary**: 修复在添加辅料到项目方案时，项目选择下拉框显示错误的问题。当前无论选择哪个项目，下拉框总是显示第一个项目的名称，而方案列表显示正确。
- **Purpose**: 确保用户在选择项目时能够正确看到所选项目的名称，提高用户体验和操作准确性。
- **Target Users**: 使用智能辅料库系统的用户，特别是需要将辅料添加到项目方案的用户。

## Goals
- 修复项目选择下拉框显示错误的问题，确保选择哪个项目就显示哪个项目的名称。
- 保持方案列表的正确显示功能。
- 确保修复不会影响其他功能。

## Non-Goals (Out of Scope)
- 不修改项目和方案的其他功能。
- 不改变项目和方案的数据结构。
- 不修改其他组件的功能。

## Background & Context
- 当前在 MainLayout.vue 中，项目选择下拉框使用 Element Plus 的 el-select 组件，绑定了 selectedProject 变量。
- 项目列表通过 loadProjects 函数从后端获取，并存储在 projectList 中。
- 当选择项目时，会触发 handleProjectChange 函数，加载该项目的方案列表。
- 问题是：无论选择哪个项目，下拉框显示的总是第一个项目的名称，而方案列表显示正确。
- 已经尝试添加 value-key="id" 属性，但问题仍然存在。

## Functional Requirements
- **FR-1**: 项目选择下拉框应正确显示所选项目的名称。
- **FR-2**: 选择项目后，应正确加载并显示该项目的方案列表。
- **FR-3**: 修复不应影响其他功能的正常运行。

## Non-Functional Requirements
- **NFR-1**: 修复应保持代码的可读性和可维护性。
- **NFR-2**: 修复应符合现有代码风格和架构。
- **NFR-3**: 修复应在不影响系统性能的情况下完成。

## Constraints
- **Technical**: 使用 Element Plus 组件库，Vue 3 框架。
- **Business**: 修复应在不影响现有功能的情况下完成。
- **Dependencies**: 依赖后端 API 获取项目和方案数据。

## Assumptions
- 后端 API 返回的项目数据结构是正确的，每个项目都有唯一的 id 和正确的 projectName。
- Element Plus 的 el-select 组件在正确使用时能够正确显示所选值。

## Acceptance Criteria

### AC-1: 项目选择下拉框显示正确
- **Given**: 用户打开“选择项目方案”对话框
- **When**: 用户从“选择项目”下拉框中选择一个项目
- **Then**: 下拉框应显示所选项目的名称，而不是第一个项目的名称
- **Verification**: `human-judgment`
- **Notes**: 验证时应测试选择多个不同项目的情况

### AC-2: 方案列表显示正确
- **Given**: 用户选择了一个项目
- **When**: 系统加载该项目的方案列表
- **Then**: “选择方案”下拉框应显示该项目的方案列表，而不是其他项目的方案
- **Verification**: `human-judgment`
- **Notes**: 验证时应测试选择不同项目时方案列表的更新情况

### AC-3: 其他功能正常
- **Given**: 修复完成后
- **When**: 用户使用其他功能
- **Then**: 其他功能应正常运行，不受修复的影响
- **Verification**: `human-judgment`
- **Notes**: 验证时应测试添加辅料到项目方案的完整流程

## Open Questions
- [ ] 项目列表数据结构是否正确？
- [ ] Element Plus 组件的使用方式是否正确？
- [ ] 是否存在其他因素导致下拉框显示错误？