# 登录系统重构 - 产品需求文档

## Overview
- **Summary**: 重构登录系统，移除验证码功能，只保留手机号或邮箱登录方式
- **Purpose**: 简化登录流程，提高用户体验，减少不必要的验证步骤
- **Target Users**: 系统所有用户

## Goals
- 移除登录系统中的验证码功能
- 重构相关代码逻辑，确保登录流程正常工作
- 保留手机号或邮箱登录的选择功能
- 确保登录安全性不受影响

## Non-Goals (Out of Scope)
- 不修改其他系统功能
- 不改变现有的用户认证机制
- 不影响系统的其他安全措施

## Background & Context
- 当前系统使用Vue 3 + Spring Boot + JWT进行用户认证
- 目前登录系统包含验证码功能，在连续输错密码三次后需要输入验证码
- 用户反馈验证码功能增加了登录复杂度，希望简化登录流程

## Functional Requirements
- **FR-1**: 移除前端登录表单中的验证码输入字段
- **FR-2**: 移除后端验证码验证逻辑
- **FR-3**: 保留手机号或邮箱登录的选择功能
- **FR-4**: 确保登录流程正常工作，无验证码干扰

## Non-Functional Requirements
- **NFR-1**: 登录性能不劣于现有系统
- **NFR-2**: 登录安全性不低于现有系统
- **NFR-3**: 代码重构后保持可读性和可维护性

## Constraints
- **Technical**: 基于现有Vue 3 + Spring Boot + JWT架构
- **Dependencies**: 无新增依赖

## Assumptions
- 移除验证码后，系统安全性仍然满足要求
- 用户通过手机号或邮箱登录的方式足够安全

## Acceptance Criteria

### AC-1: 验证码字段移除
- **Given**: 用户打开登录页面
- **When**: 查看登录表单
- **Then**: 登录表单中不存在验证码输入字段
- **Verification**: `human-judgment`

### AC-2: 登录功能正常
- **Given**: 用户输入正确的手机号/邮箱和密码
- **When**: 点击登录按钮
- **Then**: 登录成功，跳转到系统首页
- **Verification**: `programmatic`

### AC-3: 错误处理正常
- **Given**: 用户输入错误的手机号/邮箱或密码
- **When**: 点击登录按钮
- **Then**: 显示错误提示信息，不要求输入验证码
- **Verification**: `programmatic`

### AC-4: 代码重构完成
- **Given**: 开发人员查看代码
- **When**: 检查登录相关代码
- **Then**: 不存在验证码相关的代码逻辑
- **Verification**: `human-judgment`

## Open Questions
- [ ] 是否需要保留验证码相关的数据库表结构？
- [ ] 是否需要保留验证码相关的配置项？