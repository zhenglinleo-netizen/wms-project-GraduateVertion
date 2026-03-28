package com.example.wms.service.impl;

import com.example.wms.entity.Product;
import com.example.wms.entity.MaterialCategory;
import com.example.wms.entity.MaterialType;
import com.example.wms.mapper.ProductMapper;
import com.example.wms.mapper.MaterialCategoryMapper;
import com.example.wms.mapper.MaterialTypeMapper;
import com.example.wms.mapper.SchemeItemMapper;
import com.example.wms.mapper.RequirementItemMapper;
import com.example.wms.mapper.PurchaseOrderItemMapper;
import com.example.wms.mapper.InventoryMapper;
import com.example.wms.mapper.SupplierProductMapper;
import com.example.wms.service.ProductService;
import com.example.wms.service.MinioService;
import com.example.wms.service.MilvusService;
import com.example.wms.service.MultimodalEmbeddingService;
import com.example.wms.service.InventoryService;
import com.example.wms.utils.CacheKeyUtil;
import com.example.wms.utils.CacheManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private MaterialCategoryMapper categoryMapper;
    @Autowired
    private MaterialTypeMapper materialTypeMapper;
    @Autowired
    private SchemeItemMapper schemeItemMapper;
    @Autowired
    private RequirementItemMapper requirementItemMapper;
    @Autowired
    private PurchaseOrderItemMapper purchaseOrderItemMapper;
    @Autowired
    private InventoryMapper inventoryMapper;
    @Autowired
    private SupplierProductMapper supplierProductMapper;
    @Autowired(required = false)
    private CacheManager cacheManager;
    @Autowired(required = false)
    private MinioService minioService;
    @Autowired(required = false)
    private MilvusService milvusService;
    @Autowired(required = false)
    private MultimodalEmbeddingService multimodalEmbeddingService;
    
    @Autowired
    private InventoryService inventoryService;

    @Override
    public List<Product> getAllProducts() {
        if (cacheManager != null) {
            String cacheKey = CacheKeyUtil.getProductListKey();
            List<Product> products = cacheManager.get(cacheKey, List.class);
            if (products != null) {
                return products;
            }
        }
        List<Product> products = productMapper.selectAll();
        // 确保返回非 null 列表
        if (products == null) {
            products = new ArrayList<>();
        }
        if (cacheManager != null) {
            String cacheKey = CacheKeyUtil.getProductListKey();
            cacheManager.set(cacheKey, products, CacheKeyUtil.DEFAULT_EXPIRE_TIME);
        }
        return products;
    }

    @Override
    public List<Product> getProductsByCondition(Product product) {
        return productMapper.selectByCondition(product);
    }

    @Override
    public Product getProductById(Long id) {
        if (cacheManager != null) {
            String cacheKey = CacheKeyUtil.getProductKey(id);
            Product product = cacheManager.get(cacheKey, Product.class);
            if (product != null) {
                return product;
            }
        }
        Product product = productMapper.selectById(id);
        if (product != null && cacheManager != null) {
            String cacheKey = CacheKeyUtil.getProductKey(id);
            cacheManager.set(cacheKey, product, CacheKeyUtil.DEFAULT_EXPIRE_TIME);
        }
        return product;
    }

    @Override
    public Product getProductByFileHash(String fileHash) {
        if (cacheManager != null) {
            String cacheKey = CacheKeyUtil.getProductByFileHashKey(fileHash);
            Product product = cacheManager.get(cacheKey, Product.class);
            if (product != null) {
                return product;
            }
        }
        Product product = productMapper.selectByFileHash(fileHash);
        if (product != null && cacheManager != null) {
            String cacheKey = CacheKeyUtil.getProductByFileHashKey(fileHash);
            cacheManager.set(cacheKey, product, CacheKeyUtil.DEFAULT_EXPIRE_TIME);
        }
        return product;
    }

    @Override
    public int saveProduct(Product product) {
        if (productMapper.selectByCode(product.getProductCode()) != null) {
            throw new RuntimeException("商品编码已存在");
        }
        
        if (product.getFileHash() != null && !product.getFileHash().isEmpty()) {
            Product existingProduct = productMapper.selectByFileHash(product.getFileHash());
            if (existingProduct != null) {
                throw new RuntimeException("该辅料图片已存在，无法重复添加");
            }
        }
        
        if (product.getStatus() == null) {
            product.setStatus(2);
        }
        if (product.getUnit() == null || product.getUnit().isEmpty()) {
            product.setUnit("件");
        }
        if (product.getCategoryId() == null) {
            if (product.getCategory() != null && !product.getCategory().isEmpty()) {
                MaterialCategory cat = categoryMapper.selectByName(product.getCategory());
                if (cat == null) {
                    MaterialCategory newCat = new MaterialCategory();
                    newCat.setCategoryName(product.getCategory());
                    newCat.setParentId(0L);
                    newCat.setSortOrder(0);
                    newCat.setDescription(null);
                    categoryMapper.insert(newCat);
                    product.setCategoryId(newCat.getId());
                } else {
                    product.setCategoryId(cat.getId());
                }
            }
        }
        
        if (product.getMaterial() != null && !product.getMaterial().isEmpty()) {
            MaterialType materialType = materialTypeMapper.selectByName(product.getMaterial());
            if (materialType == null) {
                MaterialType newMaterialType = new MaterialType();
                newMaterialType.setTypeName(product.getMaterial());
                newMaterialType.setDescription(null);
                materialTypeMapper.insert(newMaterialType);
            }
        }
        
        int result = productMapper.insert(product);
        
        if (result > 0) {
            if (cacheManager != null) {
                cacheManager.deletePattern(CacheKeyUtil.getPattern("product:"));
            }
            
            // 生成并存储向量
            if (multimodalEmbeddingService != null && milvusService != null) {
                try {
                    Map<String, Object> materialInfo = new java.util.HashMap<>();
                    materialInfo.put("auxiliaryName", product.getProductName() != null ? product.getProductName() : "");
                    materialInfo.put("type", product.getType() != null ? product.getType() : "");
                    materialInfo.put("style", product.getStyle() != null ? product.getStyle() : "");
                    materialInfo.put("material", product.getMaterial() != null ? product.getMaterial() : "");
                    materialInfo.put("color", product.getColor() != null ? product.getColor() : "");
                    materialInfo.put("category", product.getCategory() != null ? product.getCategory() : "");
                    materialInfo.put("specification", product.getSpecification() != null ? product.getSpecification() : "");
                    materialInfo.put("description", product.getDescription() != null ? product.getDescription() : "");
                    materialInfo.put("unit", product.getUnit() != null ? product.getUnit() : "");
                    materialInfo.put("productCode", product.getProductCode() != null ? product.getProductCode() : "");
                    
                    log.info("构建的辅料信息: {}", materialInfo);
                    
                    // 尝试从Minio获取图片文件
                    org.springframework.web.multipart.MultipartFile imageFile = null;
                    if (minioService != null && product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                        try {
                            String imageUrl = product.getImageUrl();
                            final String filename;
                            if (imageUrl.contains("/")) {
                                filename = imageUrl.substring(imageUrl.lastIndexOf("/") + 1);
                            } else {
                                filename = imageUrl;
                            }
                            // 从Minio获取图片并转换为MultipartFile
                            byte[] imageBytes = minioService.getFile(filename);
                            if (imageBytes != null && imageBytes.length > 0) {
                                // 创建一个简单的MultipartFile实现
                                imageFile = new org.springframework.web.multipart.MultipartFile() {
                                    @Override
                                    public String getName() {
                                        return filename;
                                    }
                                    
                                    @Override
                                    public String getOriginalFilename() {
                                        return filename;
                                    }
                                    
                                    @Override
                                    public String getContentType() {
                                        return "image/jpeg";
                                    }
                                    
                                    @Override
                                    public boolean isEmpty() {
                                        return imageBytes.length == 0;
                                    }
                                    
                                    @Override
                                    public long getSize() {
                                        return imageBytes.length;
                                    }
                                    
                                    @Override
                                    public byte[] getBytes() throws java.io.IOException {
                                        return imageBytes;
                                    }
                                    
                                    @Override
                                    public java.io.InputStream getInputStream() throws java.io.IOException {
                                        return new java.io.ByteArrayInputStream(imageBytes);
                                    }
                                    
                                    @Override
                                    public void transferTo(java.io.File dest) throws java.io.IOException, IllegalStateException {
                                        java.nio.file.Files.write(dest.toPath(), imageBytes);
                                    }
                                };
                                log.info("成功从Minio获取图片: {}, 大小: {} 字节", filename, imageBytes.length);
                            } else {
                                log.warn("从Minio获取的图片为空或大小为0");
                            }
                        } catch (Exception e) {
                            log.warn("获取图片失败: {}", e.getMessage());
                        }
                    } else {
                        log.warn("图片URL为空或Minio服务不可用");
                    }
                    
                    log.info("开始生成向量...");
                    List<Float> vector = multimodalEmbeddingService.embedMaterial(materialInfo, imageFile);
                    
                    // 检查生成的向量是否为零向量
                    boolean isZeroVector = true;
                    float sum = 0.0f;
                    for (Float value : vector) {
                        if (Math.abs(value) > 1e-6) {
                            isZeroVector = false;
                        }
                        sum += Math.abs(value);
                    }
                    
                    log.info("生成的向量维度: {}, 元素绝对值之和: {}, 是否为零向量: {}", vector.size(), sum, isZeroVector);
                    
                    if (isZeroVector) {
                        log.error("错误: 生成了零向量！");
                    } else {
                        List<List<Float>> vectors = new ArrayList<>();
                        vectors.add(vector);
                        List<Long> ids = new ArrayList<>();
                        ids.add(product.getId());
                        
                        // 只存储到materials_multi集合（新的多模态向量）
                        milvusService.insert("materials_multi", null, vectors, ids);
                        log.info("辅料 {} 多模态向量化并存储成功", product.getProductName());
                    }
                } catch (Exception e) {
                    log.error("辅料多模态向量化失败: {}", e.getMessage(), e);
                }
            }
        }
        
        return result;
    }

    @Override
    public int updateProduct(Product product) {
        if (product.getStatus() != null && product.getStatus() == 2 && product.getPrice() != null && product.getPrice().compareTo(java.math.BigDecimal.ZERO) > 0) {
            product.setStatus(1);
        }
        
        int result = productMapper.update(product);
        
        // 更新库存信息
        if (product.getStock() != null) {
            // 检查库存预警
            com.example.wms.entity.Inventory inventory = new com.example.wms.entity.Inventory();
            inventory.setProductId(product.getId());
            inventory.setProductCode(product.getProductCode());
            inventory.setQuantity(product.getStock());
            inventory.setAlertThreshold(product.getStockThreshold() != null ? product.getStockThreshold() : product.getAlertThreshold());
            inventoryService.updateInventory(inventory, "业务员库存调整");
        }
        
        if (result > 0) {
            if (cacheManager != null) {
                cacheManager.deletePattern(CacheKeyUtil.getPattern("product:"));
            }
            
            // 只有当影响向量生成的字段变更时，才更新向量
            // 影响向量生成的字段：productName, type, style
            // 上下架操作（只修改status字段）不需要更新向量
            boolean hasVectorRelatedChanges = false;
            if (product.getId() != null) {
                // 获取数据库中的原始记录
                Product originalProduct = productMapper.selectById(product.getId());
                if (originalProduct != null) {
                    // 检查向量相关字段是否有变更
                    if (product.getProductName() != null && !product.getProductName().equals(originalProduct.getProductName())) {
                        hasVectorRelatedChanges = true;
                    }
                    if (product.getType() != null && !product.getType().equals(originalProduct.getType())) {
                        hasVectorRelatedChanges = true;
                    }
                    if (product.getStyle() != null && !product.getStyle().equals(originalProduct.getStyle())) {
                        hasVectorRelatedChanges = true;
                    }
                }
            }
            
            // 只有当修改了向量相关字段时，才更新向量
            if (multimodalEmbeddingService != null && milvusService != null && hasVectorRelatedChanges) {
                try {
                    // 先删除旧向量
                    milvusService.deleteById("materials_multi", product.getId());
                    
                    // 生成新向量
                    Map<String, Object> materialInfo = new java.util.HashMap<>();
                    materialInfo.put("auxiliaryName", product.getProductName() != null ? product.getProductName() : "");
                    materialInfo.put("type", product.getType() != null ? product.getType() : "");
                    materialInfo.put("style", product.getStyle() != null ? product.getStyle() : "");
                    materialInfo.put("material", product.getMaterial() != null ? product.getMaterial() : "");
                    materialInfo.put("color", product.getColor() != null ? product.getColor() : "");
                    materialInfo.put("category", product.getCategory() != null ? product.getCategory() : "");
                    materialInfo.put("specification", product.getSpecification() != null ? product.getSpecification() : "");
                    materialInfo.put("description", product.getDescription() != null ? product.getDescription() : "");
                    materialInfo.put("unit", product.getUnit() != null ? product.getUnit() : "");
                    materialInfo.put("productCode", product.getProductCode() != null ? product.getProductCode() : "");
                    
                    log.info("构建的辅料信息: {}", materialInfo);
                    
                    // 尝试从Minio获取图片文件
                    org.springframework.web.multipart.MultipartFile imageFile = null;
                    if (minioService != null && product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                        try {
                            String imageUrl = product.getImageUrl();
                            final String filename;
                            if (imageUrl.contains("/")) {
                                filename = imageUrl.substring(imageUrl.lastIndexOf("/") + 1);
                            } else {
                                filename = imageUrl;
                            }
                            // 从Minio获取图片并转换为MultipartFile
                            byte[] imageBytes = minioService.getFile(filename);
                            if (imageBytes != null && imageBytes.length > 0) {
                                // 创建一个简单的MultipartFile实现
                                imageFile = new org.springframework.web.multipart.MultipartFile() {
                                    @Override
                                    public String getName() {
                                        return filename;
                                    }
                                    
                                    @Override
                                    public String getOriginalFilename() {
                                        return filename;
                                    }
                                    
                                    @Override
                                    public String getContentType() {
                                        return "image/jpeg";
                                    }
                                    
                                    @Override
                                    public boolean isEmpty() {
                                        return imageBytes.length == 0;
                                    }
                                    
                                    @Override
                                    public long getSize() {
                                        return imageBytes.length;
                                    }
                                    
                                    @Override
                                    public byte[] getBytes() throws java.io.IOException {
                                        return imageBytes;
                                    }
                                    
                                    @Override
                                    public java.io.InputStream getInputStream() throws java.io.IOException {
                                        return new java.io.ByteArrayInputStream(imageBytes);
                                    }
                                    
                                    @Override
                                    public void transferTo(java.io.File dest) throws java.io.IOException, IllegalStateException {
                                        java.nio.file.Files.write(dest.toPath(), imageBytes);
                                    }
                                };
                                log.info("成功从Minio获取图片: {}, 大小: {} 字节", filename, imageBytes.length);
                            } else {
                                log.warn("从Minio获取的图片为空或大小为0");
                            }
                        } catch (Exception e) {
                            log.warn("获取图片失败: {}", e.getMessage());
                        }
                    } else {
                        log.warn("图片URL为空或Minio服务不可用");
                    }
                    
                    log.info("开始生成向量...");
                    List<Float> vector = multimodalEmbeddingService.embedMaterial(materialInfo, imageFile);
                    
                    // 检查生成的向量是否为零向量
                    boolean isZeroVector = true;
                    float sum = 0.0f;
                    for (Float value : vector) {
                        if (Math.abs(value) > 1e-6) {
                            isZeroVector = false;
                        }
                        sum += Math.abs(value);
                    }
                    
                    log.info("生成的向量维度: {}, 元素绝对值之和: {}, 是否为零向量: {}", vector.size(), sum, isZeroVector);
                    
                    if (isZeroVector) {
                        log.error("错误: 生成了零向量！");
                    } else {
                        List<List<Float>> vectors = new ArrayList<>();
                        vectors.add(vector);
                        List<Long> ids = new ArrayList<>();
                        ids.add(product.getId());
                        
                        // 只存储到materials_multi集合（新的多模态向量）
                        milvusService.insert("materials_multi", null, vectors, ids);
                        log.info("辅料 {} 多模态向量更新成功", product.getProductName());
                    }
                } catch (Exception e) {
                    log.error("辅料多模态向量更新失败: {}", e.getMessage(), e);
                }
            }
        }
        
        return result;
    }

    @Override
    public int deleteProduct(Long id) {
        Product product = productMapper.selectById(id);
        
        Product updateProduct = new Product();
        updateProduct.setId(id);
        updateProduct.setStatus(-1);
        int result = productMapper.update(updateProduct);
        
        if (result > 0) {
            if (cacheManager != null) {
                cacheManager.deletePattern(CacheKeyUtil.getPattern("product:"));
            }
            log.info("软删除辅料成功: ID=" + id);
        }
        
        return result;
    }

    @Override
    public List<Product> getDeletedProducts() {
        return productMapper.selectDeleted();
    }

    @Override
    public int restoreProduct(Long id) {
        Product updateProduct = new Product();
        updateProduct.setId(id);
        updateProduct.setStatus(2);
        int result = productMapper.update(updateProduct);
        
        if (result > 0) {
            if (cacheManager != null) {
                cacheManager.deletePattern(CacheKeyUtil.getPattern("product:"));
            }
            log.info("恢复辅料成功: ID=" + id);
        }
        
        return result;
    }

    @Override
    @Transactional
    public int permanentlyDeleteProduct(Long id) {
        Product product = productMapper.selectById(id);
        
        if (product != null) {
            log.info("开始删除辅料: ID={}, 名称={}", id, product.getProductName());
            
            // 级联删除相关记录
            try {
                // 删除方案明细
                int schemeItemCount = schemeItemMapper.deleteSchemeItemsByMaterialId(id);
                log.info("删除方案明细: {} 条", schemeItemCount);
                
                // 删除需求明细
                int requirementItemCount = requirementItemMapper.deleteByMaterialId(id);
                log.info("删除需求明细: {} 条", requirementItemCount);
                
                // 删除订单明细
                int orderItemCount = purchaseOrderItemMapper.deleteByMaterialId(id);
                log.info("删除订单明细: {} 条", orderItemCount);
                
                // 删除库存记录
                int inventoryCount = inventoryMapper.deleteByProductId(id);
                log.info("删除库存记录: {} 条", inventoryCount);
                
                // 删除供应商-辅料关系
                int supplierProductCount = supplierProductMapper.deleteByProductId(id);
                log.info("删除供应商-辅料关系: {} 条", supplierProductCount);
                
                // 删除辅料本身
                int result = productMapper.deleteById(id);
                
                if (result > 0) {
                    if (cacheManager != null) {
                        cacheManager.deletePattern(CacheKeyUtil.getPattern("product:"));
                    }
                    
                    if (minioService != null) {
                        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                            try {
                                String imageUrl = product.getImageUrl();
                                String filename = imageUrl;
                                if (imageUrl.contains("/")) {
                                    filename = imageUrl.substring(imageUrl.lastIndexOf("/") + 1);
                                }
                                minioService.deleteFile(filename);
                                log.info("删除主图成功: " + filename);
                            } catch (Exception e) {
                                log.warn("删除主图失败: " + e.getMessage());
                            }
                        }
                        
                        if (product.getImages() != null && !product.getImages().isEmpty()) {
                            try {
                                String imagesJson = product.getImages();
                                if (imagesJson.startsWith("[")) {
                                    String[] imageUrls = imagesJson.substring(1, imagesJson.length() - 1).split(",");
                                    for (String imageUrlStr : imageUrls) {
                                        String imageUrl = imageUrlStr.trim().replace("\"", "");
                                        if (!imageUrl.isEmpty()) {
                                            try {
                                                String filename = imageUrl;
                                                if (imageUrl.contains("/")) {
                                                    filename = imageUrl.substring(imageUrl.lastIndexOf("/") + 1);
                                                }
                                                minioService.deleteFile(filename);
                                                log.info("删除多图成功: " + filename);
                                            } catch (Exception e) {
                                                log.warn("删除多图失败: " + e.getMessage());
                                            }
                                        }
                                    }
                                }
                            } catch (Exception e) {
                                log.warn("处理多图删除失败: " + e.getMessage());
                            }
                        }
                        
                        if (milvusService != null) {
                            try {
                                // 尝试删除Milvus向量数据
                                // 注意：这里可能会触发Protobuf版本冲突错误
                                // 但我们已经在MilvusServiceImpl中添加了错误处理
                                milvusService.deleteById("materials", id);
                                milvusService.deleteById("materials_text", id);
                                milvusService.deleteById("materials_multi", id);
                                log.info("删除Milvus向量数据成功: ID=" + id);
                            } catch (Exception e) {
                                // 即使Milvus删除失败，也不影响辅料的删除
                                // 记录错误但继续执行
                                log.warn("删除Milvus向量数据失败: " + e.getMessage());
                                // 不抛出异常，确保删除操作能够正常完成
                            }
                        }
                    }
                    log.info("永久删除辅料成功: ID=" + id);
                    return result;
                } else {
                    log.warn("删除辅料失败: ID=" + id);
                    return 0;
                }
            } catch (Exception e) {
                log.error("删除辅料时发生异常: " + e.getMessage(), e);
                throw e; // 抛出异常，触发事务回滚
            }
        } else {
            log.warn("辅料不存在: ID=" + id);
            return 0;
        }
    }

    @Override
    public int batchDeleteProducts(List<Long> ids) {
        int count = 0;
        for (Long id : ids) {
            Product product = productMapper.selectById(id);
            if (product != null) {
                Product updateProduct = new Product();
                updateProduct.setId(id);
                updateProduct.setStatus(-1);
                int result = productMapper.update(updateProduct);
                if (result > 0) {
                    count++;
                }
            }
        }
        
        if (count > 0 && cacheManager != null) {
            cacheManager.deletePattern(CacheKeyUtil.getPattern("product:"));
        }
        
        log.info("批量软删除辅料成功: 数量=" + count);
        return count;
    }
}




