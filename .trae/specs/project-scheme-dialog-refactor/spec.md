# 项目方案对话框重构 - 产品需求文档

## Overview
- **Summary**: 重构智能辅料库中的项目方案对话框，将辅料卡片和辅料详情中使用的两个功能相同的对话框合并为一个可重复使用的组件，减少代码冗余。
- **Purpose**: 提高代码的可维护性和一致性，避免重复代码造成的维护困难。
- **Target Users**: 开发人员和使用智能辅料库系统的用户。

## Goals
- 合并两个功能相同的"选择项目方案"对话框为一个可重复使用的组件。
- 确保组件在辅料卡片和辅料详情中都能正常工作。
- 提高代码的可维护性和可读性。
- 保持功能的一致性和用户体验的连贯性。

## Non-Goals (Out of Scope)
- 不修改项目和方案的核心功能。
- 不改变对话框的基本UI结构和交互流程。
- 不影响其他组件的功能。

## Background & Context
- 当前在智能辅料库中，存在两个功能相同的"选择项目方案"对话框：
  1. 辅料卡片中的购物车图标点击后显示的对话框
  2. 辅料详情中"加入项目方案"按钮点击后显示的对话框
- 这两个对话框功能完全相同，但代码重复，导致维护困难和潜在的不一致性。
- 已经创建了一个可重复使用的 ProjectSchemeDialog 组件，但导入时遇到了问题。

## Functional Requirements
- **FR-1**: 创建一个可重复使用的 ProjectSchemeDialog 组件，包含项目选择和方案选择功能。
- **FR-2**: 修改辅料卡片中的代码，使用新创建的 ProjectSchemeDialog 组件。
- **FR-3**: 修改辅料详情中的代码，使用新创建的 ProjectSchemeDialog 组件。
- **FR-4**: 确保组件在两个场景中都能正常工作，功能保持一致。

## Non-Functional Requirements
- **NFR-1**: 组件应具有良好的可维护性和可读性。
- **NFR-2**: 组件应遵循现有的代码风格和架构。
- **NFR-3**: 组件应能正确处理导入路径问题，确保在不同文件中都能正确导入。

## Constraints
- **Technical**: 使用 Vue 3 框架和 Element Plus 组件库。
- **Business**: 修复应在不影响现有功能的情况下完成。
- **Dependencies**: 依赖后端 API 获取项目和方案数据。

## Assumptions
- 两个对话框的功能完全相同，可以合并为一个组件。
- 组件的导入路径问题可以通过使用相对路径解决。

## Acceptance Criteria

### AC-1: 组件创建成功
- **Given**: 开发环境已搭建
- **When**: 创建 ProjectSchemeDialog 组件
- **Then**: 组件应包含项目选择和方案选择功能，且代码结构清晰
- **Verification**: `human-judgment`

### AC-2: 辅料卡片使用新组件
- **Given**: ProjectSchemeDialog 组件已创建
- **When**: 修改辅料卡片中的代码
- **Then**: 辅料卡片中的购物车图标点击后应显示新的 ProjectSchemeDialog 组件，功能正常
- **Verification**: `human-judgment`

### AC-3: 辅料详情使用新组件
- **Given**: ProjectSchemeDialog 组件已创建
- **When**: 修改辅料详情中的代码
- **Then**: 辅料详情中的"加入项目方案"按钮点击后应显示新的 ProjectSchemeDialog 组件，功能正常
- **Verification**: `human-judgment`

### AC-4: 导入路径问题解决
- **Given**: ProjectSchemeDialog 组件已创建
- **When**: 在不同文件中导入组件
- **Then**: 导入应成功，无错误
- **Verification**: `programmatic`

## Open Questions
- [ ] 组件的导入路径问题是否已完全解决？
- [ ] 组件在两个场景中的使用是否都正常？