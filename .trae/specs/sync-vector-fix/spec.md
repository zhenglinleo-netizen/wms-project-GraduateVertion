# 同步产品向量功能编译错误修复 Spec

## Overview
- **Summary**: 修复同步产品向量功能中的后端编译错误，包括 Product 类缺少 getImage() 方法和 MockMultipartFile 未定义的问题。
- **Purpose**: 解决同步产品向量功能的编译错误，确保功能正常运行。
- **Target Users**: 系统管理员，使用同步产品向量功能的用户。

## Goals
- 修复 Product 类缺少 getImage() 方法的问题
- 修复 MockMultipartFile 未定义的问题
- 确保同步产品向量功能能够正常编译和运行

## Non-Goals (Out of Scope)
- 不修改产品向量同步的核心逻辑
- 不改变前端界面的实现

## Background & Context
在智能辅料库页面点击"同步产品向量"按钮时，后端出现编译错误，导致功能无法使用。错误信息显示：
1. `The method getImage() is undefined for the type Product`
2. `MockMultipartFile cannot be resolved to a type`

## Functional Requirements
- **FR-1**: 系统 SHALL 能够编译并运行同步产品向量功能
- **FR-2**: 系统 SHALL 能够正确处理产品图片的同步到 Milvus 向量数据库

## Non-Functional Requirements
- **NFR-1**: 代码 SHALL 符合 Java 编译标准
- **NFR-2**: 功能 SHALL 能够在现有环境中正常运行

## Constraints
- **Technical**: 保持现有代码结构和功能逻辑不变
- **Dependencies**: 依赖现有的 Product 实体类和相关服务

## Assumptions
- Product 类的图片字段是 imageUrl 或 images
- 需要使用 Spring MockMultipartFile 类

## Acceptance Criteria

### AC-1: 编译通过
- **Given**: 后端代码修改完成
- **When**: 执行 Maven 编译命令
- **Then**: 编译成功，无错误
- **Verification**: `programmatic`

### AC-2: 同步功能正常
- **Given**: 编译成功
- **When**: 点击"同步产品向量"按钮
- **Then**: 功能正常执行，无错误
- **Verification**: `human-judgment`

## Open Questions
- [ ] Product 类的图片字段应该使用 imageUrl 还是 images？
- [ ] 是否需要添加 getImage() 方法到 Product 类，还是修改调用代码？
