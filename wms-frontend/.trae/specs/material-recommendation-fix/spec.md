# 辅料相似推荐功能修复 - 产品需求文档

## Overview
- **Summary**: 修复辅料详情对话框中相似辅料推荐功能的错误处理问题，当辅料向量数据不存在时避免显示错误提示，改为优雅处理。
- **Purpose**: 提升用户体验，避免因为向量数据不存在而显示错误弹窗，让相似辅料推荐功能更加稳健。
- **Target Users**: 使用辅料管理系统的用户，特别是查看辅料详情的用户。

## Goals
- 修复相似辅料推荐功能的错误处理逻辑
- 当辅料向量数据不存在时，不显示错误提示，而是显示"暂无相似辅料"
- 当推荐服务暂时不可用时，显示友好的错误提示
- 确保功能在各种情况下都能正常运行

## Non-Goals (Out of Scope)
- 不修改后端向量存储逻辑
- 不添加新的推荐算法
- 不修改其他功能模块

## Background & Context
- 当用户点击进入辅料详情对话框时，系统会自动加载相似辅料推荐
- 目前当辅料的向量数据不存在时，会显示错误提示"该辅料的向量数据不存在，无法提供相似推荐"
- 前端有两个地方调用相似辅料推荐 API：MainLayout.vue 和 material.js
- MainLayout.vue 已经有正确的错误处理，但 material.js 缺少相应处理
- 错误发生在 material.js 的 showDetail 方法中，当调用 recommendProducts API 失败时的错误处理

## Functional Requirements
- **FR-1**: 当辅料向量数据不存在时，应显示"暂无相似辅料"而不是错误提示
- **FR-2**: 当推荐服务暂时不可用时，应显示友好的错误提示
- **FR-3**: 确保相似辅料推荐功能在各种情况下都能正常运行

## Non-Functional Requirements
- **NFR-1**: 错误处理应该优雅，不影响用户体验
- **NFR-2**: 代码应该具有可维护性，与现有代码风格一致
- **NFR-3**: 修复后功能应该稳定可靠

## Constraints
- **Technical**: 保持现有后端 API 不变，只修改前端错误处理
- **Business**: 尽快修复以提升用户体验
- **Dependencies**: 依赖现有的 recommendProducts API

## Assumptions
- 后端 API 会在向量数据不存在时返回错误信息
- 前端需要正确处理这些错误情况
- 辅料向量数据已经正确存入 materials_multi 集合中

## Acceptance Criteria

### AC-1: 向量数据不存在时的处理
- **Given**: 用户查看一个没有向量数据的辅料详情
- **When**: 系统尝试加载相似辅料推荐
- **Then**: 系统应显示"暂无相似辅料"，不显示错误提示
- **Verification**: `human-judgment`
- **Notes**: 确保用户体验不受影响

### AC-2: 推荐服务不可用时的处理
- **Given**: 推荐服务暂时不可用
- **When**: 系统尝试加载相似辅料推荐
- **Then**: 系统应显示友好的错误提示
- **Verification**: `human-judgment`
- **Notes**: 错误提示应该清晰明了

### AC-3: 功能正常运行
- **Given**: 用户查看一个有向量数据的辅料详情
- **When**: 系统尝试加载相似辅料推荐
- **Then**: 系统应正常显示相似辅料推荐
- **Verification**: `human-judgment`
- **Notes**: 确保正常情况下功能不受影响

## Open Questions
- [ ] 确认是否需要在其他地方添加类似的错误处理