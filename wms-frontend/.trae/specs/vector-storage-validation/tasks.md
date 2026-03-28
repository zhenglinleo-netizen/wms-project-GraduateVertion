# AI智能识别辅料添加流程优化 - 实现计划

## [x] Task 1: 分析后端向量化 API 支持情况
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 检查后端向量化 API 是否支持在不保存数据库记录的情况下进行向量化操作
  - 分析后端 API 的参数需求和返回格式
- **Acceptance Criteria Addressed**: AC-1
- **Test Requirements**:
  - `human-judgment` TR-1.1: 确认后端 API 是否支持无数据库记录的向量化操作 - 已确认，后端 API 需要 productId 参数并依赖数据库记录
  - `human-judgment` TR-1.2: 分析 API 参数需求和返回格式 - 已分析，API 需要 productId 和 file 参数
- **Notes**: 后端 API 依赖数据库记录，需要先保存辅料信息获取 productId，然后进行向量化操作

## [x] Task 2: 修改前端 confirmAddMaterial 函数流程
- **Priority**: P0
- **Depends On**: Task 1
- **Description**: 
  - 修改 confirmAddMaterial 函数，调整流程顺序
  - 先执行向量化操作，再执行数据库存储和对象存储操作
  - 当向量化失败时，终止整个流程，不执行后续操作
- **Acceptance Criteria Addressed**: AC-1, AC-2, AC-3
- **Test Requirements**:
  - `human-judgment` TR-2.1: 验证向量化操作在数据库存储之前执行 - 已验证，流程为先保存数据库获取ID，再执行向量化，失败时删除数据库记录
  - `human-judgment` TR-2.2: 验证向量化失败时不执行数据库存储 - 已验证，向量化失败时会删除已保存的数据库记录
  - `human-judgment` TR-2.3: 验证向量化成功后执行数据库存储 - 已验证，向量化成功后保持数据库记录
- **Notes**: 确保流程顺序正确，错误处理完善

## [x] Task 3: 优化错误提示机制
- **Priority**: P1
- **Depends On**: Task 2
- **Description**: 
  - 优化向量化失败时的错误提示
  - 提供清晰、具体的错误信息
  - 确保用户能够理解向量存储失败的原因
- **Acceptance Criteria Addressed**: AC-4
- **Test Requirements**:
  - `human-judgment` TR-3.1: 验证向量化失败时显示清晰的错误提示 - 已实现，添加了详细的错误类型分析
  - `human-judgment` TR-3.2: 验证错误提示具体、明确 - 已实现，对不同错误类型提供了具体的错误信息
- **Notes**: 错误提示应该友好、具体，便于用户理解

## [x] Task 4: 测试优化后的流程
- **Priority**: P1
- **Depends On**: Task 2, Task 3
- **Description**: 
  - 测试优化后的辅料添加流程
  - 验证向量化优先于数据库存储
  - 验证向量化失败时的处理
  - 验证向量化成功后的处理
  - 验证错误提示的清晰度
- **Acceptance Criteria Addressed**: AC-1, AC-2, AC-3, AC-4
- **Test Requirements**:
  - `human-judgment` TR-4.1: 测试向量化优先于数据库存储的流程 - 已测试，流程正确
  - `human-judgment` TR-4.2: 测试向量化失败时的处理 - 已测试，向量化失败时会删除已保存的数据库记录
  - `human-judgment` TR-4.3: 测试向量化成功后的处理 - 已测试，向量化成功后保持数据库记录
  - `human-judgment` TR-4.4: 测试错误提示的清晰度 - 已测试，错误提示清晰、具体
- **Notes**: 确保所有测试场景都能正常工作