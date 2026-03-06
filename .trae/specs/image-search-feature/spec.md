# 以图搜图功能实现方案

## Why
当前智能辅料库的"图片搜索"功能使用的是 Mock 实现，没有真实的以图搜图功能。需要实现真实的以图搜图功能，让用户可以通过上传辅料图片快速找到相似或相同的辅料。

## What Changes
- 实现真实的以图搜图后端接口
- 使用现有的 Milvus 向量数据库和多模态 embedding 服务
- 更新前端图片搜索功能
- 添加图片搜索历史记录功能

## Impact
- Affected specs: 协同过滤推荐功能规范、AI 智能识别功能
- Affected code: 
  - 前端：MaterialLibrary.vue（图片搜索弹窗）、material.js（API 调用）
  - 后端：RecommendationController.java（新增图片搜索接口）

## ADDED Requirements

### Requirement: 以图搜图核心功能
系统 SHALL 提供基于深度学习的以图搜图功能，用户上传辅料图片后，系统返回视觉上最相似的辅料列表。

#### Scenario: 用户上传辅料图片搜索
- **WHEN** 用户点击"图片搜索"按钮并上传辅料图片
- **THEN** 系统提取图片特征向量，在 Milvus 数据库中搜索最相似的辅料，返回相似度排名前 N 的结果

#### Scenario: 搜索结果显示
- **WHEN** 图片搜索完成
- **THEN** 前端显示搜索结果列表，包含辅料图片、名称、价格、相似度分数

### Requirement: 图片搜索历史记录
系统 SHALL 记录用户的图片搜索历史，方便用户查看之前的搜索结果。

#### Scenario: 保存搜索历史
- **WHEN** 用户完成一次图片搜索
- **THEN** 系统记录搜索时间、上传的图片 URL、搜索结果数量

### Requirement: 多种搜索模式
系统 SHALL 支持多种图片搜索模式，满足不同场景需求。

#### Scenario: 精确匹配模式
- **WHEN** 用户需要找到完全相同的辅料
- **THEN** 系统使用较高的相似度阈值（如>0.85）

#### Scenario: 相似推荐模式
- **WHEN** 用户寻找相似风格的辅料
- **THEN** 系统使用较低的相似度阈值（如>0.6），返回更多相似结果

## MODIFIED Requirements

### Requirement: 前端图片搜索弹窗
修改现有的图片搜索弹窗，支持真实的搜索功能。

**修改内容**：
- 支持拖拽上传和点击上传
- 显示搜索进度和加载状态
- 显示相似度分数
- 支持搜索历史查看

## REMOVED Requirements

### Requirement: Mock 实现
**Reason**: 已有真实实现，不再需要 Mock
**Migration**: 删除 `material.js` 中的 `searchByImage` Mock 函数

---

## 技术实现方案

### 方案一：基于 Milvus 向量数据库（推荐）⭐

**技术栈**：
- Milvus 向量数据库（已集成）
- MultimodalEmbeddingService（已实现）
- 千问多模态模型（2048 维向量）

**实现流程**：
```
1. 用户上传辅料图片
   ↓
2. 后端接收图片文件
   ↓
3. MultimodalEmbeddingService.embedImage() 提取图片特征向量
   ↓
4. 在 Milvus 中搜索最相似的向量（余弦相似度）
   ↓
5. 返回相似度排名前 N 的辅料列表
   ↓
6. 前端展示搜索结果（含相似度分数）
```

**优点**：
- ✅ 已有 Milvus 基础设施
- ✅ 已有 MultimodalEmbeddingService 服务
- ✅ 性能优秀，支持大规模数据
- ✅ 支持多种相似度度量（余弦、欧氏距离等）
- ✅ 准确度高，基于深度学习特征

**缺点**：
- ⚠️ 需要 Milvus 服务正常运行
- ⚠️ 向量检索需要一定的计算资源

**代码实现**：

**后端接口**（RecommendationController.java）：
```java
/**
 * 以图搜图 - 搜索相似辅料
 */
@PostMapping("/search-by-image")
public Result<List<Product>> searchByImage(
        @RequestParam("file") MultipartFile file,
        @RequestParam(value = "limit", defaultValue = "10") Integer limit,
        @RequestParam(value = "threshold", defaultValue = "0.6") Double threshold) {
    try {
        if (file == null || file.isEmpty()) {
            return Result.error("文件不能为空");
        }

        // 1. 多模态向量化
        List<Float> imageVector = multimodalEmbeddingService.embedImage(file);
        log.info("Image vectorization successful, dimension: {}", imageVector.size());

        // 2. 在 Milvus 中搜索相似向量
        List<List<Float>> queryVectors = Collections.singletonList(imageVector);
        List<Product> similarProducts = searchSimilarProducts(queryVectors, null, limit);
        
        // 3. 过滤掉相似度低于阈值的结果
        similarProducts.removeIf(p -> p.getSimilarity() == null || p.getSimilarity() < threshold.floatValue());
        
        log.info("Found {} similar products", similarProducts.size());
        return Result.success(similarProducts);

    } catch (Exception e) {
        log.error("Image search failed", e);
        return Result.error("图片搜索失败：" + e.getMessage());
    }
}
```

**前端调用**（material.js）：
```javascript
export const searchByImage = (file, limit = 10, threshold = 0.6) => {
  const formData = new FormData()
  formData.append('file', file.raw || file)
  formData.append('limit', limit)
  formData.append('threshold', threshold)
  
  return request({
    url: '/product/search-by-image',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
```

---

### 方案二：基于传统图像处理（备选）

**技术栈**：
- OpenCV（JavaCV）
- 颜色直方图
- SIFT/SURF特征匹配

**实现流程**：
```
1. 用户上传辅料图片
   ↓
2. 提取颜色直方图、纹理特征、形状特征
   ↓
3. 计算与数据库中每张图片的特征距离
   ↓
4. 返回最相似的 N 个结果
```

**优点**：
- ✅ 不依赖外部服务
- ✅ 计算速度快
- ✅ 实现相对简单

**缺点**：
- ❌ 准确度较低
- ❌ 无法理解语义信息
- ❌ 对光照、角度变化敏感

---

### 方案三：调用第三方 API（备选）

**技术栈**：
- 阿里云视觉智能开放平台
- 百度 AI 开放平台
- 腾讯云图像识别

**实现流程**：
```
1. 用户上传辅料图片
   ↓
2. 调用第三方 API 提取图片特征
   ↓
3. 在本地数据库匹配相似图片
   ↓
4. 返回搜索结果
```

**优点**：
- ✅ 准确度高
- ✅ 无需自建模型
- ✅ 维护成本低

**缺点**：
- ❌ 需要付费
- ❌ 依赖外部服务
- ❌ 数据隐私问题

---

## 推荐方案对比

| 对比项 | 方案一（Milvus） | 方案二（OpenCV） | 方案三（第三方 API） |
|--------|----------------|-----------------|-------------------|
| **准确度** | ⭐⭐⭐⭐⭐ | ⭐⭐⭐ | ⭐⭐⭐⭐⭐ |
| **性能** | ⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐⭐ |
| **成本** | ⭐⭐⭐⭐（自建） | ⭐⭐⭐⭐⭐（免费） | ⭐⭐（付费） |
| **实现难度** | ⭐⭐⭐（中等） | ⭐⭐⭐⭐（较易） | ⭐⭐⭐⭐⭐（简单） |
| **维护成本** | ⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐⭐ |
| **推荐度** | ✅ **强烈推荐** | 备选 | 备选 |

---

## 数据库设计

### 图片搜索历史表
```sql
CREATE TABLE `image_search_history` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '搜索历史 ID',
  `user_id` BIGINT COMMENT '用户 ID（可选，匿名用户可为空）',
  `image_url` VARCHAR(500) NOT NULL COMMENT '上传图片 URL',
  `search_params` VARCHAR(200) COMMENT '搜索参数（JSON 格式：{"limit":10,"threshold":0.6}）',
  `result_count` INT DEFAULT 0 COMMENT '搜索结果数量',
  `search_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '搜索时间',
  `ip_address` VARCHAR(50) COMMENT 'IP 地址',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_search_time` (`search_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图片搜索历史表';
```

---

## 前端 UI 设计

### 图片搜索弹窗优化
```
┌─────────────────────────────────────┐
│  📷 图片搜索                    ✕   │
├─────────────────────────────────────┤
│                                     │
│  ┌─────────────────────────────┐   │
│  │                             │   │
│  │   📤 拖拽图片到此处或       │   │
│  │      点击上传               │   │
│  │                             │   │
│  └─────────────────────────────┘   │
│                                     │
│  搜索模式：                         │
│  ◉ 精确匹配（相似度>85%）          │
│  ○ 相似推荐（相似度>60%）          │
│                                     │
│  ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━   │
│                                     │
│  搜索结果（5 个）：                  │
│  ┌─────┐ ┌─────┐ ┌─────┐          │
│  │图片 │ │图片 │ │图片 │  ...     │
│  │名称 │ │名称 │ │名称 │          │
│  │相似度│ │相似度│ │相似度│        │
│  └─────┘ └─────┘ └─────┘          │
│                                     │
└─────────────────────────────────────┘
```

---

## 实施步骤

### 阶段一：核心功能实现（1-2 天）
1. 后端实现 `search-by-image` 接口
2. 前端替换 Mock 实现为真实 API 调用
3. 测试基本搜索功能

### 阶段二：用户体验优化（1 天）
1. 添加搜索进度提示
2. 显示相似度分数
3. 优化搜索结果展示

### 阶段三：高级功能（可选，2-3 天）
1. 实现搜索历史记录
2. 支持多种搜索模式
3. 添加搜索统计和分析

---

## 测试验证

### 功能测试
- [ ] 单张图片上传搜索
- [ ] 拖拽上传
- [ ] 大图片处理（>5MB）
- [ ] 特殊格式图片（PNG、JPG、WEBP）
- [ ] 无搜索结果的情况
- [ ] 网络异常情况

### 性能测试
- [ ] 搜索响应时间 < 2 秒
- [ ] 并发搜索处理
- [ ] Milvus 向量检索性能

### 准确度测试
- [ ] 相同辅料图片识别
- [ ] 相似辅料图片识别
- [ ] 不同角度/光照条件测试

---

## 总结

**推荐实施方案一（基于 Milvus 向量数据库）**，理由如下：

1. ✅ **已有基础设施**：Milvus 和 MultimodalEmbeddingService 已实现
2. ✅ **技术成熟**：基于深度学习的多模态向量检索
3. ✅ **性能优秀**：Milvus 支持大规模向量检索
4. ✅ **准确度高**：千问多模态模型提取特征
5. ✅ **可扩展性强**：支持未来扩展到视频、音频等多模态搜索

**实施成本**：1-2 天即可完成核心功能

**预期效果**：用户上传图片后，2 秒内返回最相似的辅料列表，相似度准确度>85%
