# 推荐功能用户登录检查修复 - Product Requirement Document

## Overview
- **Summary**: 修复智能辅料库推荐按钮点击后显示"请先登录"提示但用户已登录的问题
- **Purpose**: 解决用户登录状态检查不正确的问题，确保已登录用户可以正常使用推荐功能
- **Target Users**: 已登录的系统用户

## Goals
- 修复推荐按钮的用户登录检查逻辑
- 确保推荐功能能正常工作

## Non-Goals (Out of Scope)
- 不修改推荐算法的核心逻辑
- 不修改其他用户认证相关功能

## Background & Context
用户登录后点击智能辅料库的"推荐"按钮，出现"请先登录以获取个性化推荐"提示，但用户实际上已经登录。问题分析：
1. 登录时用户信息被正确设置到 userStore
2. 页面刷新或路由切换时，路由守卫通过 getCurrentUser() 获取用户信息
3. 但推荐按钮检查 userStore.user?.id 时可能因为某些原因获取不到

## Functional Requirements
- **FR-1**: 推荐按钮应该正确识别已登录用户
- **FR-2**: 推荐功能在用户登录后应该正常工作

## Non-Functional Requirements
- **NFR-1**: 用户体验应该流畅，不应该出现误报
- **NFR-2**: 修复应该不影响其他功能

## Constraints
- **Technical**: 使用现有的 Pinia store 和路由守卫机制

## Assumptions
- 用户确实已登录并有有效的 token
- getCurrentUser() API 正常工作

## Acceptance Criteria

### AC-1: 已登录用户能正常使用推荐功能
- **Given**: 用户已成功登录系统
- **When**: 用户点击智能辅料库的"推荐"按钮
- **Then**: 系统不应该显示"请先登录"提示，应该正常获取推荐列表
- **Verification**: `human-judgment`

### AC-2: 登录状态检查逻辑健壮
- **Given**: 用户已登录且页面刷新过
- **When**: 检查 userStore.user?.id
- **Then**: 应该能正确获取到用户 ID
- **Verification**: `programmatic`

## Open Questions
- [ ] 是否有其他页面也有类似的登录状态检查问题？
