# 以图搜图功能实现计划

## 任务列表

### [x] Task 1: 后端实现图片搜索接口
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 在 RecommendationController 中添加 `search-by-image` 接口
  - 支持可配置的搜索数量（limit）和相似度阈值（threshold）
  - 复用现有的 MultimodalEmbeddingService 和 MilvusService
  - 添加异常处理和日志记录
- **Acceptance Criteria Addressed**: [AC-1]
- **Test Requirements**:
  - `programmatic` TR-1.1: POST /product/search-by-image 接口可正常调用
  - `programmatic` TR-1.2: 返回结果包含相似度分数
  - `programmatic` TR-1.3: 支持 limit 和 threshold 参数
  - `human-judgement` TR-1.4: 搜索准确度>85%
- **Notes**: 核心功能，优先实现。已完成后端接口和拦截器配置。

### [x] Task 2: 前端替换 Mock 实现
- **Priority**: P0
- **Depends On**: [Task 1]
- **Description**: 
  - 删除 material.js 中的 searchByImage Mock 函数
  - 实现真实的 API 调用
  - 支持文件上传和参数传递
  - 添加错误处理
- **Acceptance Criteria Addressed**: [AC-2]
- **Test Requirements**:
  - `programmatic` TR-2.1: 调用 /product/search-by-image 接口
  - `programmatic` TR-2.2: 正确传递 FormData 参数
  - `human-judgement` TR-2.3: 搜索结果正确显示
- **Notes**: 依赖后端接口完成。已完成前端 API 调用和 UI 处理逻辑。

### [ ] Task 3: 优化用户体验
- **Priority**: P1
- **Depends On**: [Task 2]
- **Description**: 
  - 添加搜索进度提示
  - 显示相似度分数
  - 优化搜索结果展示（网格布局）
  - 添加图片预览功能
  - 支持拖拽上传
- **Acceptance Criteria Addressed**: [AC-3]
- **Test Requirements**:
  - `human-judgement` TR-3.1: 搜索过程有加载动画
  - `human-judgement` TR-3.2: 相似度分数显示正确
  - `human-judgement` TR-3.3: 支持拖拽上传
  - `human-judgement` TR-3.4: UI 响应式设计
- **Notes**: 提升用户体验。相似度分数已添加。

### [ ] Task 4: 实现搜索历史记录
- **Priority**: P2
- **Depends On**: [Task 1]
- **Description**: 
  - 创建 image_search_history 表
  - 后端记录搜索历史
  - 前端展示历史搜索记录
  - 支持点击历史记录查看结果
- **Acceptance Criteria Addressed**: [AC-4]
- **Test Requirements**:
  - `programmatic` TR-4.1: 搜索历史记录到数据库
  - `human-judgement` TR-4.2: 前端可查看历史记录
  - `human-judgement` TR-4.3: 历史记录包含必要信息
- **Notes**: 可选功能，提升用户体验

### [ ] Task 5: 测试与优化
- **Priority**: P1
- **Depends On**: [Task 1, Task 2, Task 3]
- **Description**: 
  - 功能测试（各种场景）
  - 性能测试（响应时间）
  - 准确度测试（相似度算法）
  - 优化搜索参数
- **Acceptance Criteria Addressed**: [AC-1, AC-2, AC-3]
- **Test Requirements**:
  - `programmatic` TR-5.1: 搜索响应时间 < 2 秒
  - `human-judgement` TR-5.2: 相同图片识别准确度>90%
  - `human-judgement` TR-5.3: 相似图片识别准确度>85%
  - `human-judgement` TR-5.4: 支持多种图片格式
- **Notes**: 确保功能质量

# Task Dependencies
- Task 2 depends on Task 1
- Task 3 depends on Task 2
- Task 4 depends on Task 1
- Task 5 depends on Task 1, Task 2, Task 3
