# 同步产品向量功能修复 Spec

## Overview
- **Summary**: 修复同步产品向量功能中的 `getAllProducts()` 方法返回 null 导致的同步失败问题。
- **Purpose**: 确保同步产品向量功能能够正常获取产品列表并进行向量同步。
- **Target Users**: 系统管理员，使用同步产品向量功能的用户。

## Goals
- 修复 `ProductService.getAllProducts()` 方法返回 null 的问题
- 确保同步产品向量功能能够正常运行
- 提高系统的健壮性和错误处理能力

## Non-Goals (Out of Scope)
- 不修改向量同步的核心逻辑
- 不改变前端界面的实现

## Background & Context
在智能辅料库页面点击"同步产品向量"按钮时，后端出现错误，错误信息显示：
- `getAllProducts() returned null`
- `syncProductsToMilvus() failed: null`

这表明 `productService.getAllProducts()` 方法返回了 null，导致同步过程无法正常进行。

## Functional Requirements
- **FR-1**: 系统 SHALL 能够正确获取产品列表
- **FR-2**: 系统 SHALL 能够处理 `getAllProducts()` 返回 null 的情况
- **FR-3**: 同步产品向量功能 SHALL 能够正常运行

## Non-Functional Requirements
- **NFR-1**: 系统 SHALL 具有健壮的错误处理机制
- **NFR-2**: 系统 SHALL 提供清晰的错误信息

## Constraints
- **Technical**: 保持现有代码结构和功能逻辑不变
- **Dependencies**: 依赖现有的 ProductService 实现

## Assumptions
- `ProductService.getAllProducts()` 方法应该返回产品列表，而不是 null
- 可能存在数据库连接问题或查询异常

## Acceptance Criteria

### AC-1: 产品列表获取成功
- **Given**: 数据库中有产品数据
- **When**: 调用 `productService.getAllProducts()`
- **Then**: 返回非 null 的产品列表
- **Verification**: `programmatic`

### AC-2: 同步功能正常
- **Given**: 产品列表获取成功
- **When**: 点击"同步产品向量"按钮
- **Then**: 功能正常执行，无错误
- **Verification**: `human-judgment`

### AC-3: 错误处理
- **Given**: 产品列表获取失败
- **When**: 点击"同步产品向量"按钮
- **Then**: 显示友好的错误信息，不崩溃
- **Verification**: `human-judgment`

## Open Questions
- [ ] `ProductService.getAllProducts()` 方法为什么返回 null？
- [ ] 数据库中是否有产品数据？
- [ ] 是否存在数据库连接问题？
