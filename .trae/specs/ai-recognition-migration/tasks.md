# AI智能识别功能迁移 - 实现计划

## [x] Task 1: 在Product.vue中添加AI智能识别按钮
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 在辅料管理库的操作栏中添加"AI智能识别"按钮
  - 确保按钮只对管理员可见
- **Acceptance Criteria Addressed**: AC-1
- **Test Requirements**:
  - `human-judgement` TR-1.1: 管理员登录后应能看到"AI智能识别"按钮
  - `human-judgement` TR-1.2: 非管理员用户不应看到该按钮
- **Notes**: 按钮样式应与智能辅料库中的按钮保持一致

## [x] Task 2: 实现AI识别对话框组件
- **Priority**: P0
- **Depends On**: Task 1
- **Description**: 
  - 在Product.vue中添加AI识别对话框，包括上传区域、识别进度、识别结果展示等
  - 确保对话框的UI与智能辅料库中的对话框保持一致
- **Acceptance Criteria Addressed**: AC-2, AC-3, AC-4
- **Test Requirements**:
  - `human-judgement` TR-2.1: 点击"AI智能识别"按钮应弹出对话框
  - `human-judgement` TR-2.2: 对话框应包含图片上传区域，支持拖拽和点击上传
  - `human-judgement` TR-2.3: 上传图片后应显示"开始AI识别"按钮
- **Notes**: 对话框的结构和样式应与MaterialLibrary.vue中的AI识别对话框保持一致

## [x] Task 3: 实现AI识别相关方法
- **Priority**: P0
- **Depends On**: Task 2
- **Description**: 
  - 实现handleFileChange、startAIRecognition、retryRecognition等方法
  - 确保这些方法与智能辅料库中的实现保持一致
- **Acceptance Criteria Addressed**: AC-3
- **Test Requirements**:
  - `human-judgement` TR-3.1: 点击"开始AI识别"按钮后应显示识别进度
  - `human-judgement` TR-3.2: 识别完成后应展示识别结果
  - `programmatic` TR-3.3: 识别过程应调用正确的后端API
- **Notes**: 方法实现应参考MaterialLibrary.vue中的对应方法

## [x] Task 4: 实现识别结果校正功能
- **Priority**: P0
- **Depends On**: Task 3
- **Description**: 
  - 实现人工校正表单和相关方法
  - 确保校正功能与智能辅料库中的实现保持一致
- **Acceptance Criteria Addressed**: AC-4
- **Test Requirements**:
  - `human-judgement` TR-4.1: 识别完成后应显示人工校正选项
  - `human-judgement` TR-4.2: 应能对识别结果进行修改和保存
- **Notes**: 校正表单的结构和功能应与MaterialLibrary.vue中的校正表单保持一致

## [x] Task 5: 实现辅料添加功能
- **Priority**: P0
- **Depends On**: Task 4
- **Description**: 
  - 实现confirmAddMaterial方法，将识别结果添加为新辅料
  - 确保添加功能与智能辅料库中的实现保持一致
- **Acceptance Criteria Addressed**: AC-5
- **Test Requirements**:
  - `programmatic` TR-5.1: 点击"添加到辅料库"按钮后应成功保存新辅料
  - `programmatic` TR-5.2: 保存后应更新辅料列表
- **Notes**: 添加功能应参考MaterialLibrary.vue中的confirmAddMaterial方法

## [x] Task 6: 实现识别历史记录功能
- **Priority**: P1
- **Depends On**: Task 5
- **Description**: 
  - 在Product.vue中添加"识别历史"按钮和历史记录对话框
  - 实现loadRecognitionHistory、saveToHistory、deleteRecognitionHistory等方法
- **Acceptance Criteria Addressed**: AC-6
- **Test Requirements**:
  - `human-judgement` TR-6.1: 点击"识别历史"按钮应弹出历史记录对话框
  - `human-judgement` TR-6.2: 对话框应显示所有AI识别的历史记录
  - `human-judgement` TR-6.3: 应能删除历史记录
- **Notes**: 历史记录功能应与MaterialLibrary.vue中的实现保持一致

## [x] Task 7: 测试和验证
- **Priority**: P0
- **Depends On**: Task 6
- **Description**: 
  - 测试所有迁移功能的正常运行
  - 确保功能与智能辅料库中的实现保持一致
  - 验证数据的正确性和完整性
- **Acceptance Criteria Addressed**: AC-1, AC-2, AC-3, AC-4, AC-5, AC-6
- **Test Requirements**:
  - `human-judgement` TR-7.1: 所有功能应正常运行
  - `programmatic` TR-7.2: 数据应正确保存和显示
  - `human-judgement` TR-7.3: 用户界面应与智能辅料库保持一致
- **Notes**: 测试时应确保所有功能都能正常工作，包括图片上传、AI识别、结果校正和辅料添加