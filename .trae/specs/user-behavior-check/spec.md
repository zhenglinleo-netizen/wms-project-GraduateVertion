# 用户行为记录检查报告

## Why
用户询问什么时候会记录用户行为用于推荐功能，需要检查相关代码是否正确实现了用户行为记录。

## What Changes
- 检查现有用户行为记录的实现情况
- 识别已实现的行为记录场景
- 识别缺失的行为记录场景
- 添加采购行为记录功能

## Impact
- Affected specs: 协同过滤推荐功能规范
- Affected code: 
  - 前端：MaterialLibrary.vue
  - 后端：UserBehaviorServiceImpl.java, RecommendationController.java, PurchaseOrderServiceImpl.java

## 已实现的用户行为记录

### 1. 收藏行为记录
**触发时机**：用户点击收藏按钮收藏辅料
**实现位置**：MaterialLibrary.vue:1072
**代码**：
```javascript
const toggleFavorite = async (materialId) => {
  if (favoriteMaterials.value.has(materialId)) {
    favoriteMaterials.value.delete(materialId)
    ElMessage.success('已取消收藏')
  } else {
    favoriteMaterials.value.add(materialId)
    ElMessage.success('已添加到收藏')
    if (userStore.user?.id) {
      try {
        await recordBehavior(userStore.user.id, materialId, 'favorite')
      } catch (e) {
        console.warn('记录收藏行为失败:', e)
      }
    }
  }
  localStorage.setItem('materialFavorites', JSON.stringify([...favoriteMaterials.value]))
}
```
**状态**：✅ 已实现

### 2. 添加到方案行为记录
**触发时机**：用户将辅料添加到项目方案
**实现位置**：MaterialLibrary.vue:2591
**代码**：
```javascript
if (res.code === 200) {
  ElMessage.success(`已将 ${currentMaterialForProject.value.productName} 加入方案`)
  projectSchemeDialogVisible.value = false
  selectedProject.value = null
  selectedScheme.value = null
  if (userStore.user?.id && currentMaterialForProject.value) {
    try {
      await recordBehavior(userStore.user.id, currentMaterialForProject.value.id, 'add_to_scheme')
    } catch (e) {
      console.warn('记录添加方案行为失败:', e)
    }
  }
  currentMaterialForProject.value = null
}
```
**状态**：✅ 已实现

### 3. 浏览行为记录
**触发时机**：用户点击查看详情按钮或点击辅料卡片
**实现位置**：MaterialLibrary.vue:2306-2316
**代码**：
```javascript
// 记录浏览行为
if (userStore.user?.id) {
  try {
    await recordBehavior(userStore.user.id, item.id, 'browse')
    console.log('浏览行为已记录:', userStore.user.id, item.id)
  } catch (e) {
    console.warn('记录浏览行为失败:', e)
  }
}
```
**状态**：✅ 已实现

### 4. 采购行为记录
**触发时机**：用户创建采购订单时（从需求单生成采购订单）
**实现位置**：PurchaseOrderServiceImpl.java:187-203
**代码**：
```java
// 记录用户采购行为（每个辅料明细记录一次）
Long userId = order.getCreatorId();
if (userId != null) {
    try {
        for (PurchaseOrderItem item : orderItems) {
            if (item.getMaterialId() != null) {
                userBehaviorService.recordBehavior(userId, item.getMaterialId(), "purchase");
                System.out.println("=== 记录采购行为：userId=" + userId + ", materialId=" + item.getMaterialId());
            }
        }
    } catch (Exception e) {
        System.err.println("=== 记录采购行为失败：" + e.getMessage());
        e.printStackTrace();
        // 不抛出异常，不影响采购订单创建
    }
}
```
**状态**：✅ 已实现

### 5. 后端行为记录服务
**实现位置**：UserBehaviorServiceImpl.java:31-40
**代码**：
```java
@Override
public void recordBehavior(Long userId, Long materialId, String behaviorType) {
    UserBehavior behavior = new UserBehavior();
    behavior.setUserId(userId);
    behavior.setMaterialId(materialId);
    behavior.setBehaviorType(behaviorType);
    behavior.setWeight(BEHAVIOR_WEIGHTS.getOrDefault(behaviorType, new BigDecimal("1.0")));
    behavior.setCreateTime(LocalDateTime.now());
    userBehaviorMapper.insert(behavior);
    log.info("Recorded user behavior: userId={}, materialId={}, type={}", userId, materialId, behaviorType);
}
```
**状态**：✅ 已实现

## 行为权重设置

后端已定义的行为权重：
- 浏览 (browse): 1.0
- 收藏 (favorite): 2.0
- 添加到方案 (add_to_scheme): 3.0
- 采购 (purchase): 5.0

## 总结

**已实现**：
- ✅ 收藏行为记录 - 用户点击收藏按钮
- ✅ 添加到方案行为记录 - 用户将辅料添加到项目方案
- ✅ 浏览行为记录 - 用户查看详情时
- ✅ 采购行为记录 - 用户创建采购订单时
- ✅ 后端行为记录服务 - UserBehaviorService 完整实现

**行为数据如何使用**：
1. 数据积累：用户在系统中的各种操作被记录到 user_behavior 表
2. 相似度计算：基于用户的历史行为计算用户之间的相似度
3. 推荐生成：找到相似用户喜欢的辅料，生成个性化推荐
4. 实时更新：每次用户操作都会实时更新推荐结果

**采购行为说明**：
- 采购行为在从需求单生成采购订单时记录
- 每个采购订单项（每个辅料）记录一次采购行为
- 采购行为权重最高（5.0），表示用户明确的购买意向
- 采购行为不可逆，一旦创建采购订单即记录
