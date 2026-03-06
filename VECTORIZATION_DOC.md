# 辅料向量化功能实现文档

## 1. 功能概述

辅料向量化功能是WMS系统中的一个核心特性，它利用阿里云百炼多模态向量化API将辅料的文本信息和图片转换为高维向量，并存储到Milvus向量数据库中，为智能辅料库的相似性搜索提供支持。

### 主要功能点：
- **多模态向量化**：同时处理辅料的文本信息和图片
- **向量存储**：将向量化结果存储到Milvus向量数据库
- **相似性搜索**：基于向量相似度进行辅料搜索
- **错误处理**：完善的异常处理和重试机制
- **调试信息**：详细的日志输出，便于问题排查

## 2. 技术架构

### 2.1 技术栈
- **前端**：Vue 3, Element Plus, Axios
- **后端**：Spring Boot, Java
- **向量化API**：阿里云百炼多模态向量化API
- **向量数据库**：Milvus
- **文件存储**：MinIO（存储辅料图片）

### 2.2 架构流程图

```mermaid
sequenceDiagram
    participant User as 用户
    participant Frontend as 前端
    participant Backend as 后端
    participant BailianAPI as 阿里云百炼API
    participant Milvus as Milvus
    participant MinIO as MinIO

    User->>Frontend: 上传辅料图片
    Frontend->>Frontend: AI识别辅料信息
    Frontend->>Backend: 保存辅料信息
    Backend->>MinIO: 存储图片
    Backend-->>Frontend: 返回辅料ID
    Frontend->>Backend: 调用向量化API
    Backend->>BailianAPI: 多模态向量化
    BailianAPI-->>Backend: 返回向量数据
    Backend->>Milvus: 存储向量
    Milvus-->>Backend: 确认存储成功
    Backend-->>Frontend: 返回向量化结果
    Frontend-->>User: 显示添加结果
```

## 3. 代码实现

### 3.1 前端实现

#### 3.1.1 向量化API调用

**文件**：`wms-frontend/src/views/MaterialLibrary.vue`

**核心代码**：

```javascript
// 尝试进行向量化，但即使失败也不影响辅料添加
try {
  if (saveResult.code === 200 && saveResult.data && saveResult.data.id) {
    const productId = saveResult.data.id
    console.log('=== 向量化流程开始 ===');
    console.log('辅料保存成功，ID:', productId);
    
    // 检查上传文件是否存在
    console.log('检查上传文件状态:');
    console.log('uploadedFiles.value:', uploadedFiles.value);
    console.log('uploadedFiles.value.length:', uploadedFiles.value.length);
    console.log('第一个文件是否存在:', !!uploadedFiles.value[0]);
    console.log('第一个文件是否有raw属性:', !!uploadedFiles.value[0]?.raw);
    
    if (!uploadedFiles.value || uploadedFiles.value.length === 0 || !uploadedFiles.value[0]?.raw) {
      console.error('向量化失败: 没有可用的上传文件');
      ElMessage.warning('辅料添加成功，但向量化失败（无可用文件），相似辅料推荐功能可能受限');
    } else {
      // 调用新的向量化端点
      console.log('调用向量化端点');
      
      // 创建FormData对象
      const vectorizeFormData = new FormData();
      vectorizeFormData.append('productId', productId);
      vectorizeFormData.append('file', uploadedFiles.value[0].raw);
      
      console.log('FormData构建完成:');
      console.log('FormData包含productId:', vectorizeFormData.has('productId'));
      console.log('FormData包含file:', vectorizeFormData.has('file'));
      console.log('文件大小:', uploadedFiles.value[0].raw.size, '字节');
      console.log('文件类型:', uploadedFiles.value[0].raw.type);
      
      // 使用aiRequest实例发送请求，确保正确的baseURL和请求头
      console.log('使用aiRequest发送向量化请求');
      console.log('请求URL:', '/ai/vectorize');
      console.log('请求方法:', 'post');
      console.log('请求参数:', { productId, fileName: uploadedFiles.value[0].name });
      
      try {
        console.log('开始发送向量化请求...');
        const startTime = Date.now();
        const vectorizeData = await aiRequest({
          url: '/ai/vectorize',
          method: 'post',
          data: vectorizeFormData
        });
        const endTime = Date.now();
        console.log('向量化请求完成，耗时:', endTime - startTime, 'ms');
        console.log('向量化返回结果:', vectorizeData);
      
        if (vectorizeData.code === 200) {
          console.log('向量化成功');
          ElMessage.success('辅料添加成功，向量化完成');
        } else {
          console.error('向量化失败:', vectorizeData.message);
          // 向量化失败，仅记录错误，不影响辅料添加
          ElMessage.warning('辅料添加成功，但向量化失败，相似辅料推荐功能可能受限');
        }
      } catch (vectorizeError) {
        console.error('向量化过程中发生错误:', vectorizeError);
        console.error('错误详情:', {
          message: vectorizeError.message,
          stack: vectorizeError.stack,
          config: vectorizeError.config,
          response: vectorizeError.response
        });
        // 向量化失败，仅记录错误，不影响辅料添加
        ElMessage.warning('辅料添加成功，但向量化失败，相似辅料推荐功能可能受限');
      }
    }
  }
} catch (vectorizeOuterError) {
  console.error('向量化外层异常:', vectorizeOuterError);
  console.error('外层错误详情:', {
    message: vectorizeOuterError.message,
    stack: vectorizeOuterError.stack
  });
  // 向量化失败，仅记录错误，不影响辅料添加
  ElMessage.warning('辅料添加成功，但向量化失败，相似辅料推荐功能可能受限');
}
```

#### 3.1.2 API请求配置

**文件**：`wms-frontend/src/api/material.js`

**核心代码**：

```javascript
// 创建一个专门用于AI识别的axios实例，设置更长的超时时间
export const aiRequest = axios.create({
  baseURL: '/api',
  timeout: 60000, // 60秒超时
})

// 添加请求拦截器
aiRequest.interceptors.request.use(
  config => {
    const token = sessionStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    console.log('发送AI请求:', {
      url: config.url,
      method: config.method,
      timeout: config.timeout
    });
    return config
  },
  error => {
    console.error('AI请求发送失败:', error);
    return Promise.reject(error)
  }
)

// 添加响应拦截器
aiRequest.interceptors.response.use(
  response => {
    console.log('收到AI响应:', {
      url: response.config.url,
      status: response.status,
      data: response.data
    });
    const res = response.data
    if (res.code === 200) {
      return res
    } else {
      return Promise.reject(new Error(res.message || '请求失败'))
    }
  },
  error => {
    console.error('AI响应错误:', {
      message: error.message,
      code: error.code,
      config: error.config,
      response: error.response
    });
    return Promise.reject(error)
  }
)
```

### 3.2 后端实现

#### 3.2.1 向量化API端点

**文件**：`wms-project/src/main/java/com/example/wms/controller/AIController.java`

**核心代码**：

```java
@PostMapping("/vectorize")
public Result<String> vectorizeAndStore(@RequestParam("productId") Long productId, @RequestParam("file") MultipartFile file) {
    try {
        log.info("=== 向量化流程开始 ===");
        
        if (productId == null) {
            log.error("向量化请求失败: 辅料ID不能为空");
            return Result.error("辅料ID不能为空");
        }
        if (file == null || file.isEmpty()) {
            log.error("向量化请求失败: 文件不能为空");
            return Result.error("文件不能为空");
        }

        log.info("收到向量化请求");
        log.info("辅料ID: {}", productId);
        log.info("文件名: {}", file.getOriginalFilename());
        log.info("文件大小: {} 字节", file.getSize());
        log.info("文件类型: {}", file.getContentType());

        // 1. 获取辅料信息
        log.info("开始获取辅料信息...");
        Product product = productService.getProductById(productId);
        if (product == null) {
            log.error("向量化请求失败: 辅料不存在，ID: {}", productId);
            return Result.error("辅料不存在");
        }
        log.info("获取辅料信息成功");
        log.info("辅料名称: {}", product.getProductName());
        log.info("辅料分类: {}", product.getCategory());
        log.info("辅料类型: {}", product.getType());
        log.info("辅料材质: {}", product.getMaterial());
        log.info("辅料颜色: {}", product.getColor());
        log.info("辅料描述: {}", product.getDescription());

        // 2. 构建辅料信息Map
        log.info("开始构建辅料信息Map...");
        Map<String, Object> materialInfo = new HashMap<>();
        materialInfo.put("auxiliaryName", product.getProductName());
        materialInfo.put("category", product.getCategory());
        materialInfo.put("type", product.getType());
        materialInfo.put("material", product.getMaterial());
        materialInfo.put("color", product.getColor());
        materialInfo.put("description", product.getDescription());
        log.info("构建辅料信息Map成功");
        log.debug("辅料信息Map: {}", materialInfo);

        // 3. 多模态向量化
        log.info("开始多模态向量化...");
        long vectorizeStartTime = System.currentTimeMillis();
        List<Float> vector = multimodalEmbeddingService.embedMaterial(materialInfo, file);
        long vectorizeEndTime = System.currentTimeMillis();
        log.info("多模态向量化完成，耗时: {} ms", vectorizeEndTime - vectorizeStartTime);
        log.info("多模态向量化成功，向量维度: {}", vector.size());
        if (vector.size() > 0) {
            log.debug("向量前10个值: {}", vector.subList(0, Math.min(10, vector.size())));
            log.debug("向量后10个值: {}", vector.subList(Math.max(0, vector.size() - 10), vector.size()));
        }

        // 4. 保存向量到Milvus
        log.info("开始保存向量到Milvus...");
        log.info("准备插入数据");
        log.info("Collection名称: materials");
        log.info("插入向量数量: 1");
        log.info("辅料ID: {}", productId);
        
        List<List<Float>> vectors = new ArrayList<>();
        vectors.add(vector);
        List<Long> ids = new ArrayList<>();
        ids.add(productId);
        
        long milvusStartTime = System.currentTimeMillis();
        milvusService.insert("materials", null, vectors, ids);
        long milvusEndTime = System.currentTimeMillis();
        
        log.info("向量保存到Milvus成功");
        log.info("保存耗时: {} ms", milvusEndTime - milvusStartTime);
        log.info("collection: materials");
        log.info("辅料ID: {}", productId);
        log.info("向量维度: {}", vector.size());
        
        log.info("=== 向量化流程完成 ===");

        return Result.success("向量化并存储成功");
    } catch (Exception e) {
        log.error("向量化失败: {}", e.getMessage(), e);
        log.error("异常详情:", e);
        return Result.error("向量化失败: " + e.getMessage());
    }
}
```

#### 3.2.2 多模态向量化服务

**文件**：`wms-project/src/main/java/com/example/wms/service/impl/MultimodalEmbeddingServiceImpl.java`

**核心功能**：
- 支持文本向量化
- 支持图片向量化
- 支持多模态融合向量化
- 完善的错误处理和重试机制
- 灵活的API响应解析

#### 3.2.3 Milvus服务

**文件**：`wms-project/src/main/java/com/example/wms/service/impl/MilvusServiceImpl.java`

**核心功能**：
- 向量插入
- 向量搜索
- Collection自动创建
- 异常处理

## 4. 配置说明

### 4.1 阿里云百炼API配置

**文件**：`wms-project/src/main/resources/application.yml`

```yaml
# 阿里云百炼平台API配置
bailian:
  api-key: ${BAILIAN_API_KEY:your-bailian-api-key}
  api-url: https://bailian.aliyuncs.com/api/v1/services/embeddings/qwen3-vl-embedding/invoke
  model: qwen3-vl-embedding
  timeout: 30000
```

### 4.2 Milvus配置

**文件**：`wms-project/src/main/resources/application.yml`

```yaml
# Milvus配置
milvus:
  host: localhost
  port: 19530
  token: 
```

## 5. 调试指南

### 5.1 前端调试

1. **打开浏览器控制台**：按F12打开开发者工具，切换到Console选项卡
2. **查看向量化流程日志**：添加辅料时，控制台会输出详细的向量化过程日志
3. **检查API调用状态**：查看网络请求，确认向量化API调用是否成功
4. **错误信息分析**：如果向量化失败，控制台会输出详细的错误信息

### 5.2 后端调试

1. **查看应用日志**：Spring Boot应用的日志会输出详细的向量化过程
2. **检查阿里云百炼API调用**：日志中会显示阿里云百炼API的调用状态和响应
3. **检查Milvus操作**：日志中会显示Milvus的插入操作状态
4. **异常分析**：如果发生异常，日志会输出完整的异常堆栈

### 5.3 常见问题排查

| 问题 | 可能原因 | 解决方案 |
|------|---------|----------|
| 向量化API调用失败 | 网络连接问题 | 检查网络连接，确保可以访问阿里云百炼API |
| 向量化API返回错误 | API密钥无效 | 检查阿里云百炼API密钥是否正确 |
| Milvus插入失败 | Milvus服务未运行 | 启动Milvus服务 |
| 向量搜索无结果 | 向量数据未存储 | 检查向量化流程是否正常完成 |
| 向量化耗时过长 | 网络延迟或API响应慢 | 检查网络状态，考虑增加超时时间 |

## 6. 性能优化

### 6.1 已实现的优化

1. **重试机制**：对网络异常和服务器错误实现了自动重试
2. **超时设置**：合理的连接超时和读取超时设置
3. **日志优化**：详细的日志输出，便于问题排查
4. **异常处理**：完善的异常捕获和处理机制
5. **资源管理**：正确的资源释放，避免资源泄露

### 6.2 进一步优化建议

1. **缓存机制**：考虑对频繁访问的向量数据进行缓存
2. **批量处理**：对于批量添加辅料的场景，实现批量向量化
3. **异步处理**：将向量化过程改为异步处理，提高用户体验
4. **负载均衡**：如果部署多实例，考虑实现负载均衡
5. **监控告警**：添加向量化功能的监控和告警机制

## 7. 使用示例

### 7.1 添加辅料并触发向量化

1. **登录系统**：使用管理员账号登录WMS系统
2. **进入智能辅料库**：点击左侧菜单的"智能辅料库"
3. **上传辅料图片**：点击"AI识别辅料"按钮，上传辅料图片
4. **确认辅料信息**：AI识别后，确认或修改辅料信息
5. **保存辅料**：点击"保存"按钮，系统会自动触发向量化流程
6. **查看向量化结果**：在控制台查看向量化过程日志

### 7.2 测试相似性搜索

1. **进入智能辅料库**：点击左侧菜单的"智能辅料库"
2. **上传搜索图片**：点击"图片搜索"按钮，上传搜索图片
3. **查看搜索结果**：系统会基于向量相似度返回搜索结果

## 8. 注意事项

1. **API密钥安全**：阿里云百炼API密钥是敏感信息，请勿泄露
2. **网络连接**：向量化功能依赖网络连接，确保服务器可以访问阿里云百炼API
3. **Milvus服务**：确保Milvus服务正常运行，否则向量化功能无法正常工作
4. **图片大小**：阿里云百炼API对图片大小有限制，建议上传小于5MB的图片
5. **错误处理**：向量化失败不会影响辅料的正常添加，系统会记录错误日志

## 9. 故障排查

### 9.1 向量化失败排查步骤

1. **检查前端日志**：查看浏览器控制台的向量化过程日志
2. **检查后端日志**：查看Spring Boot应用的日志，分析错误原因
3. **检查阿里云百炼API状态**：确认阿里云百炼API是否可用
4. **检查Milvus状态**：确认Milvus服务是否正常运行
5. **检查网络连接**：确认服务器可以访问阿里云百炼API和Milvus

### 9.2 常见错误及解决方案

| 错误信息 | 原因 | 解决方案 |
|---------|------|----------|
| 阿里云百炼API请求失败 | API密钥无效或网络问题 | 检查API密钥和网络连接 |
| Milvus insert failed | Milvus服务未运行 | 启动Milvus服务 |
| 辅料不存在 | 辅料ID无效 | 检查辅料ID是否正确 |
| 文件不能为空 | 未上传图片 | 确保上传了辅料图片 |
| 向量化失败: null | 阿里云百炼API返回空响应 | 检查阿里云百炼API状态，稍后重试 |

## 10. 总结

辅料向量化功能是WMS系统中的一个重要特性，它为智能辅料库的相似性搜索提供了技术基础。通过本文档的说明，您应该已经了解了向量化功能的实现细节、使用方法和调试技巧。

如果您在使用过程中遇到任何问题，请参考本文档的调试指南和故障排查部分，或联系技术支持团队获取帮助。

---

**文档版本**：v1.1
**更新日期**：2026-02-24
**作者**：WMS开发团队
