# 登录功能参数验证失败问题分析与修复 - 产品需求文档

## Overview
- **Summary**: 分析并修复登录功能中出现的"参数验证失败"错误，确保用户能正确使用手机号或邮箱登录系统。
- **Purpose**: 解决用户在正确输入账号和密码后无法登录的问题，同时实现验证码在连续输错密码三次后才需要的功能。
- **Target Users**: 系统所有用户，特别是需要使用手机号或邮箱登录的用户。

## Goals
- 修复登录功能中的"参数验证失败"错误
- 实现验证码只在连续输错密码三次后才需要的功能
- 确保前端和后端的验证码验证逻辑一致
- 提供清晰的错误提示，区分用户不存在和密码错误的情况

## Non-Goals (Out of Scope)
- 不修改现有的用户认证机制
- 不改变现有的密码加密方式
- 不修改其他与登录无关的功能

## Background & Context
- 系统使用Vue 3 + Spring Boot + JWT实现登录功能
- 支持手机号、邮箱和用户名登录
- 已实现连续输错密码三次后需要验证码的功能
- 当前出现"参数验证失败"错误，导致用户无法正常登录

## Functional Requirements
- **FR-1**: 用户能使用手机号或邮箱正确登录系统
- **FR-2**: 验证码只在连续输错密码三次后才需要
- **FR-3**: 系统能正确区分用户不存在和密码错误的情况
- **FR-4**: 前端和后端的验证码验证逻辑保持一致

## Non-Functional Requirements
- **NFR-1**: 登录功能响应时间不超过2秒
- **NFR-2**: 验证码图片清晰可辨
- **NFR-3**: 错误提示信息清晰明确

## Constraints
- **Technical**: 基于现有的Vue 3 + Spring Boot技术栈
- **Dependencies**: 依赖JWT进行身份验证，依赖BCrypt进行密码加密

## Assumptions
- 数据库中已存在用户数据，包括手机号、邮箱和密码
- 前端和后端的网络连接正常

## Acceptance Criteria

### AC-1: 首次正确登录
- **Given**: 用户首次登录，输入正确的手机号和密码
- **When**: 点击登录按钮
- **Then**: 登录成功，无需验证码
- **Verification**: `programmatic`

### AC-2: 连续输错密码三次后登录
- **Given**: 用户连续输错密码三次
- **When**: 第四次登录时输入正确的手机号、密码和验证码
- **Then**: 登录成功
- **Verification**: `programmatic`

### AC-3: 验证码验证失败
- **Given**: 用户连续输错密码三次
- **When**: 输入正确的手机号和密码，但验证码错误
- **Then**: 提示"验证码错误"
- **Verification**: `programmatic`

### AC-4: 用户不存在
- **Given**: 用户输入不存在的手机号或邮箱
- **When**: 点击登录按钮
- **Then**: 提示"账号或密码错误"
- **Verification**: `programmatic`

### AC-5: 密码错误
- **Given**: 用户输入存在的手机号或邮箱，但密码错误
- **When**: 点击登录按钮
- **Then**: 提示"账号或密码错误"，并增加错误次数
- **Verification**: `programmatic`

## Open Questions
- [ ] 前端获取验证码时如何传递account参数？
- [ ] 后端如何处理session过期的情况？