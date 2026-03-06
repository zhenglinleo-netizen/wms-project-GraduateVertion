# 登录验证失败问题修复 - 产品需求文档

## Overview
- **Summary**: 分析并修复登录系统中的参数验证失败问题，确保用户能够使用手机号或邮箱和密码正常登录
- **Purpose**: 解决用户无法登录的问题，确保登录流程顺畅
- **Target Users**: 系统所有用户

## Goals
- 找出导致登录参数验证失败的原因
- 修复前端和/或后端的参数验证问题
- 确保用户能够使用手机号或邮箱和密码正常登录
- 验证修复后的登录功能是否正常工作

## Non-Goals (Out of Scope)
- 不修改其他系统功能
- 不重新引入验证码功能
- 不改变现有的用户认证机制

## Background & Context
- 当前系统使用Vue 3 + Spring Boot + JWT进行用户认证
- 已经移除了验证码功能，只保留手机号或邮箱登录方式
- 用户在正确输入登录信息后仍然收到"参数验证失败"的错误提示
- 前端发送请求后收到200状态码的响应，但仍然显示错误

## Functional Requirements
- **FR-1**: 找出导致参数验证失败的原因
- **FR-2**: 修复前端和/或后端的参数验证问题
- **FR-3**: 确保用户能够使用手机号或邮箱和密码正常登录
- **FR-4**: 验证修复后的登录功能是否正常工作

## Non-Functional Requirements
- **NFR-1**: 登录性能不劣于现有系统
- **NFR-2**: 登录安全性不低于现有系统
- **NFR-3**: 代码修改后保持可读性和可维护性

## Constraints
- **Technical**: 基于现有Vue 3 + Spring Boot + JWT架构
- **Dependencies**: 无新增依赖

## Assumptions
- 问题可能出在前端请求格式或后端参数验证逻辑中
- 修复后用户应该能够正常登录

## Acceptance Criteria

### AC-1: 找出参数验证失败的原因
- **Given**: 用户尝试登录系统
- **When**: 输入正确的手机号/邮箱和密码
- **Then**: 系统能够识别并记录参数验证失败的具体原因
- **Verification**: `programmatic`

### AC-2: 修复参数验证问题
- **Given**: 已找出参数验证失败的原因
- **When**: 修改前端和/或后端代码
- **Then**: 登录请求能够通过参数验证
- **Verification**: `programmatic`

### AC-3: 登录功能正常
- **Given**: 参数验证问题已修复
- **When**: 用户输入正确的手机号/邮箱和密码
- **Then**: 登录成功，跳转到系统首页
- **Verification**: `programmatic`

### AC-4: 错误处理正常
- **Given**: 用户输入错误的手机号/邮箱或密码
- **When**: 点击登录按钮
- **Then**: 显示错误提示信息，不要求输入验证码
- **Verification**: `programmatic`

## Open Questions
- [ ] 前端请求格式是否正确？
- [ ] 后端参数验证逻辑是否正确？
- [ ] 后端API响应格式是否与前端期望一致？
- [ ] 是否存在其他导致登录失败的因素？