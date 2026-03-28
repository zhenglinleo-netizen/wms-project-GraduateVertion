package com.example.wms.controller;

import com.example.wms.common.Result;
import com.example.wms.entity.Product;
import com.example.wms.entity.SearchRequest;
import com.example.wms.service.MilvusService;
import com.example.wms.service.MinioService;
import com.example.wms.service.MultimodalEmbeddingService;
import com.example.wms.service.ProductService;
import com.example.wms.service.SystemConfigService;
import com.example.wms.service.TextImageEmbeddingService;
import com.example.wms.service.UserBehaviorService;
import io.milvus.param.MetricType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/product")
public class RecommendationController {

    @Autowired
    private MilvusService milvusService;

    @Autowired
    private ProductService productService;

    @Autowired
    private MultimodalEmbeddingService multimodalEmbeddingService;

    @Autowired
    private UserBehaviorService userBehaviorService;

    @Autowired(required = false)
    private MinioService minioService;

    @Autowired
    private TextImageEmbeddingService textImageEmbeddingService;

    @Autowired
    private SystemConfigService systemConfigService;

    private static final String COLLECTION_NAME = "materials";
    private static final int VECTOR_DIMENSION = 2048; // 千问多模态向量维度
    
    private static final String TEXT_IMAGE_COLLECTION_NAME = "materials_text";
    private static final int TEXT_IMAGE_VECTOR_DIMENSION = 384; // 文本和图片融合向量维度
    
    private static final String MULTI_DIMENSION_COLLECTION_NAME = "materials_multi_dim";
    private static final int MULTI_DIMENSION_VECTOR_DIMENSION = 384; // 多维度向量维度
    
    private static final String MULTI_MODAL_COLLECTION_NAME = "materials_multi";
    private static final int MULTI_MODAL_VECTOR_DIMENSION = 1024; // 千问百炼bailian API多模态向量维度

    /**
     * 基于辅料ID推荐相似辅料
     */
    @GetMapping("/recommend/{productId}")
    public Result<List<Product>> recommend(@PathVariable Long productId) {
        long startTime = System.currentTimeMillis();
        log.info("Starting recommendation for product ID: {}", productId);
        
        try {
            // 1. Get the target product to ensure it exists
            Product product = productService.getProductById(productId);
            if (product == null) {
                log.warn("Product not found for ID: {}", productId);
                return Result.error("Product not found");
            }
            log.info("Found product: {} (ID: {})", product.getProductName(), productId);

            // 2. 使用多模态向量 (千问百炼bailian API向量化) - 使用materials_multi集合
            List<Float> multiModalVector = null;
            try {
                log.info("Attempting to get vector for product ID: {} from collection: {}", productId, MULTI_MODAL_COLLECTION_NAME);
                multiModalVector = milvusService.getVector(MULTI_MODAL_COLLECTION_NAME, productId);
                if (multiModalVector != null && !multiModalVector.isEmpty()) {
                    log.info("Successfully retrieved multi-modal vector for product ID: {}, vector size: {}", productId, multiModalVector.size());
                } else {
                    log.warn("Retrieved empty or null vector for product ID: {}", productId);
                }
            } catch (Exception e) {
                log.warn("Failed to get multi-modal vector from Milvus: {}", e.getMessage());
                // 记录详细异常信息，便于排查问题
                log.debug("Detailed error:", e);
                // Milvus服务不可用时，使用基于数据库的推荐作为fallback
                log.info("Using database-based recommendation as fallback");
                return getFallbackRecommendations(productId, product);
            }

            if (multiModalVector == null || multiModalVector.isEmpty()) {
                log.warn("No vector found for product ID: {}, using database-based recommendation as fallback", productId);
                return getFallbackRecommendations(productId, product);
            }

            // 3. Search for similar vectors using multi-modal vector
            List<List<Float>> vectors = Collections.singletonList(multiModalVector);
            log.info("Searching for similar products for product ID: {}", productId);
            List<Product> recommendedProducts = searchSimilarProductsByMultiModal(vectors, productId, 10); // 增加搜索数量
            log.info("Found {} similar products using multi-modal vector", recommendedProducts.size());

            // 4. 对推荐结果进行排序和过滤
            if (!recommendedProducts.isEmpty()) {
                log.info("Sorting and filtering recommended products");
                // 按相似度分数降序排序
                recommendedProducts.sort((p1, p2) -> {
                    float score1 = p1.getSimilarity() != null ? p1.getSimilarity() : 0;
                    float score2 = p2.getSimilarity() != null ? p2.getSimilarity() : 0;
                    return Float.compare(score2, score1);
                });
                
                // 从系统配置中获取相似度阈值
                final float minSimilarityThreshold = systemConfigService.getFloatConfigValue("recommendation.similarity.threshold", 0.0f); // 降低阈值
                log.info("Using similarity threshold: {}", minSimilarityThreshold);
                
                // 打印每个推荐产品的相似度
                for (Product p : recommendedProducts) {
                    log.info("Recommended product: {} (ID: {}), similarity: {}", p.getProductName(), p.getId(), p.getSimilarity());
                }
                
                recommendedProducts = recommendedProducts.stream()
                        .filter(p -> p.getSimilarity() != null && p.getSimilarity() >= minSimilarityThreshold)
                        .collect(java.util.stream.Collectors.toList());
                
                // 限制结果数量
                if (recommendedProducts.size() > 5) {
                    recommendedProducts = recommendedProducts.subList(0, 5);
                }
                
                log.info("Filtered and sorted to {} recommended products", recommendedProducts.size());
            }

            if (recommendedProducts.isEmpty()) {
                log.info("No similar products found for product ID: {}, using database-based recommendation as fallback", productId);
                return getFallbackRecommendations(productId, product);
            }

            long endTime = System.currentTimeMillis();
            log.info("Recommendation completed in {} ms for product ID: {}", (endTime - startTime), productId);
            log.info("Final recommended products: {}", recommendedProducts.stream().map(p -> p.getProductName()).collect(java.util.stream.Collectors.toList()));
            return Result.success(recommendedProducts);

        } catch (Exception e) {
            log.error("Recommendation failed for product ID: {}", productId, e);
            // 返回基于数据库的推荐作为fallback
            long endTime = System.currentTimeMillis();
            log.info("Recommendation failed in {} ms for product ID: {}, using database-based recommendation as fallback", (endTime - startTime), productId);
            Product product = productService.getProductById(productId);
            if (product != null) {
                return getFallbackRecommendations(productId, product);
            }
            return Result.success(new ArrayList<>());
        }
    }

    /**
     * 基于数据库的推荐作为fallback
     */
    private Result<List<Product>> getFallbackRecommendations(Long productId, Product product) {
        try {
            log.info("Generating fallback recommendations for product ID: {}", productId);
            List<Product> allProducts = productService.getAllProducts();
            List<Product> recommendedProducts = new ArrayList<>();
            
            // 基于类别和类型进行简单的相似性推荐
            for (Product p : allProducts) {
                if (p.getId().equals(productId)) {
                    continue; // 跳过当前产品
                }
                
                // 计算简单的相似度分数
                float score = 0.0f;
                if (p.getCategory() != null && product.getCategory() != null && p.getCategory().equals(product.getCategory())) {
                    score += 0.5f;
                }
                if (p.getType() != null && product.getType() != null && p.getType().equals(product.getType())) {
                    score += 0.3f;
                }
                if (p.getMaterial() != null && product.getMaterial() != null && p.getMaterial().equals(product.getMaterial())) {
                    score += 0.2f;
                }
                
                if (score > 0) {
                    p.setSimilarity(score);
                    recommendedProducts.add(p);
                }
            }
            
            // 按相似度排序
            recommendedProducts.sort((p1, p2) -> {
                float score1 = p1.getSimilarity() != null ? p1.getSimilarity() : 0;
                float score2 = p2.getSimilarity() != null ? p2.getSimilarity() : 0;
                return Float.compare(score2, score1);
            });
            
            // 限制结果数量
            if (recommendedProducts.size() > 5) {
                recommendedProducts = recommendedProducts.subList(0, 5);
            }
            
            log.info("Generated {} fallback recommendations for product ID: {}", recommendedProducts.size(), productId);
            return Result.success(recommendedProducts);
        } catch (Exception e) {
            log.error("Failed to generate fallback recommendations: {}", e.getMessage());
            return Result.success(new ArrayList<>());
        }
    }

    /**
     * 基于图片推荐相似辅料
     */
    @PostMapping("/recommend-by-image")
    public Result<List<Product>> recommendByImage(@RequestParam("file") MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return Result.error("文件不能为空");
            }

            // 1. 多模态向量化
            List<Float> imageVector = multimodalEmbeddingService.embedImage(file);
            log.info("Image vectorization successful, dimension: {}", imageVector.size());

            // 2. 搜索相似辅料
            List<List<Float>> vectors = Collections.singletonList(imageVector);
            List<Product> recommendedProducts = searchSimilarProductsByMultiModal(vectors, null, 5);

            // 3. 对推荐结果进行排序和过滤
            if (!recommendedProducts.isEmpty()) {
                // 按相似度分数降序排序
                recommendedProducts.sort((p1, p2) -> {
                    float score1 = p1.getSimilarity() != null ? p1.getSimilarity() : 0;
                    float score2 = p2.getSimilarity() != null ? p2.getSimilarity() : 0;
                    return Float.compare(score2, score1);
                });
                
                // 从系统配置中获取相似度阈值
                final float minSimilarityThreshold = systemConfigService.getFloatConfigValue("recommendation.similarity.threshold", 0.1f);
                recommendedProducts = recommendedProducts.stream()
                        .filter(p -> p.getSimilarity() != null && p.getSimilarity() >= minSimilarityThreshold)
                        .collect(java.util.stream.Collectors.toList());
                
                // 限制结果数量
                if (recommendedProducts.size() > 5) {
                    recommendedProducts = recommendedProducts.subList(0, 5);
                }
            }

            // 4. 处理结果
            if (recommendedProducts.isEmpty()) {
                log.info("No similar products found for image");
                // 可以添加一些其他的推荐策略作为 fallback
            }

            return Result.success(recommendedProducts);

        } catch (Exception e) {
            log.error("Image-based recommendation failed: {}", e.getMessage(), e);
            return Result.error("推荐失败: " + e.getMessage());
        }
    }

    /**
     * 以图搜图 - 搜索相似辅料（支持参数配置）
     * @param file 上传的图片文件
     * @param limit 返回结果数量限制，默认 10
     * @param threshold 相似度阈值，默认 0.0（内积度量）
     * @return 相似辅料列表
     */
    @PostMapping("/search-by-image")
    public Result<List<Product>> searchByImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "limit", defaultValue = "10") Integer limit,
            @RequestParam(value = "threshold", defaultValue = "0.0") Double threshold) {
        try {
            if (file == null || file.isEmpty()) {
                return Result.error("文件不能为空");
            }

            log.info("Starting image search, limit={}, threshold={}", limit, threshold);

            // 1. 多模态向量化
            List<Float> imageVector = multimodalEmbeddingService.embedImage(file);
            log.info("Image vectorization successful, dimension: {}", imageVector.size());

            // 2. 检查 Milvus 集合是否有数据
            if (!milvusService.collectionExists(MULTI_MODAL_COLLECTION_NAME)) {
                log.warn("Milvus collection {} does not exist", MULTI_MODAL_COLLECTION_NAME);
                return Result.error("Milvus 向量数据库未初始化，请先调用 /product/init-milvus 接口初始化");
            }
            
            // 3. 在 Milvus 中搜索相似向量
            List<List<Float>> queryVectors = Collections.singletonList(imageVector);
            List<Product> similarProducts = searchSimilarProductsByMultiModal(queryVectors, null, limit);
            
            log.info("Milvus search returned {} results", similarProducts.size());
            
            // 4. 不需要过滤，返回所有搜索结果
            log.info("Found {} similar products", similarProducts.size());
            
            // 5. 按相似度从高到低排序
            if (!similarProducts.isEmpty()) {
                similarProducts.sort((p1, p2) -> {
                    float score1 = p1.getSimilarity() != null ? p1.getSimilarity() : 0;
                    float score2 = p2.getSimilarity() != null ? p2.getSimilarity() : 0;
                    return Float.compare(score2, score1);
                });
            }
            
            // 6. Fallback: 如果没有结果，返回空列表
            if (similarProducts.isEmpty()) {
                log.warn("No similar products found");
                return Result.success(new ArrayList<>());
            }
            
            return Result.success(similarProducts);

        } catch (Exception e) {
            log.error("Image search failed", e);
            return Result.error("图片搜索失败：" + e.getMessage());
        }
    }

    /**
     * 以文搜图 - 搜索相似辅料（支持参数配置）
     * @param searchRequest 搜索请求参数
     * @return 相似辅料列表
     */
    @PostMapping("/search-by-text")
    public Result<List<Product>> searchByText(@RequestBody SearchRequest searchRequest) {
        long startTime = System.currentTimeMillis();
        try {
            String text = searchRequest.getText();
            Integer limit = searchRequest.getLimit() != null ? searchRequest.getLimit() : 10;
            Double threshold = searchRequest.getThreshold() != null ? searchRequest.getThreshold() : 0.0;
            
            if (text == null || text.isEmpty()) {
                return Result.error("文本描述不能为空");
            }

            log.info("Starting text search, text={}, limit={}, threshold={}", text, limit, threshold);

            // 1. 文本向量化
            List<Float> textVector = null;
            try {
                log.info("Attempting text vectorization using Bailian API");
                textVector = multimodalEmbeddingService.embedText(text);
                if (textVector != null && !textVector.isEmpty()) {
                    log.info("Text vectorization successful, dimension: {}", textVector.size());
                } else {
                    log.warn("Text vectorization returned empty or null vector");
                    return Result.error("文本向量化失败，请重试");
                }
            } catch (Exception e) {
                log.warn("Text vectorization failed: {}", e.getMessage());
                return Result.error("文本向量化失败：" + e.getMessage());
            }

            // 2. 检查 Milvus 集合是否有数据
            if (!milvusService.collectionExists(MULTI_MODAL_COLLECTION_NAME)) {
                log.warn("Milvus collection {} does not exist", MULTI_MODAL_COLLECTION_NAME);
                return Result.error("Milvus 向量数据库未初始化，请先调用 /product/init-milvus 接口初始化");
            }
            
            // 3. 在 Milvus 中搜索相似向量
            log.info("Searching for similar vectors in Milvus");
            List<List<Float>> queryVectors = Collections.singletonList(textVector);
            List<Product> similarProducts = searchSimilarProductsByMultiModal(queryVectors, null, limit);
            
            log.info("Milvus search returned {} results", similarProducts.size());
            
            // 4. 按相似度从高到低排序
            if (!similarProducts.isEmpty()) {
                log.info("Sorting search results by similarity");
                similarProducts.sort((p1, p2) -> {
                    float score1 = p1.getSimilarity() != null ? p1.getSimilarity() : 0;
                    float score2 = p2.getSimilarity() != null ? p2.getSimilarity() : 0;
                    return Float.compare(score2, score1);
                });
                
                // 打印每个搜索结果的相似度
                for (Product p : similarProducts) {
                    log.info("Search result: {} (ID: {}), similarity: {}", p.getProductName(), p.getId(), p.getSimilarity());
                }
            }
            
            // 5. Fallback: 如果没有结果，返回空列表
            if (similarProducts.isEmpty()) {
                log.warn("No similar products found for text: {}", text);
                return Result.success(new ArrayList<>());
            }
            
            long endTime = System.currentTimeMillis();
            log.info("Text search completed in {} ms, found {} similar products", (endTime - startTime), similarProducts.size());
            return Result.success(similarProducts);

        } catch (Exception e) {
            log.error("Text search failed", e);
            long endTime = System.currentTimeMillis();
            log.info("Text search failed in {} ms", (endTime - startTime));
            return Result.error("文本搜索失败：" + e.getMessage());
        }
    }

    /**
     * 初始化 Milvus 集合
     */
    @PostMapping("/init-milvus")
    public Result<String> initMilvusCollection() {
        try {
            // 检查集合是否存在
            if (!milvusService.collectionExists(TEXT_IMAGE_COLLECTION_NAME)) {
                // 创建集合
                milvusService.createCollection(TEXT_IMAGE_COLLECTION_NAME, TEXT_IMAGE_VECTOR_DIMENSION, MetricType.IP);
                log.info("Milvus collection {} created successfully", TEXT_IMAGE_COLLECTION_NAME);
                return Result.success("Milvus collection created successfully");
            } else {
                log.info("Milvus collection {} already exists", TEXT_IMAGE_COLLECTION_NAME);
                return Result.success("Milvus collection already exists");
            }
        } catch (Exception e) {
            log.error("Failed to initialize Milvus collection: {}", e.getMessage(), e);
            return Result.error("Failed to initialize Milvus collection: " + e.getMessage());
        }
    }


    


    /**
     * 搜索相似辅料（使用千问多模态向量）
     */
    private List<Product> searchSimilarProducts(List<List<Float>> vectors, Long excludeProductId, int topK) {
        List<Product> recommendedProducts = new ArrayList<>();

        try {
            // 使用内积计算相似度，适合向量相似度
            Map<Long, Float> similarMaterials = milvusService.getSimilarMaterials(TEXT_IMAGE_COLLECTION_NAME, vectors.get(0), topK + 1);

            if (similarMaterials != null && !similarMaterials.isEmpty()) {
                for (Map.Entry<Long, Float> entry : similarMaterials.entrySet()) {
                    Long materialId = entry.getKey();
                    Float score = entry.getValue();

                    // 跳过当前辅料
                    if (excludeProductId != null && materialId.equals(excludeProductId)) {
                        continue;
                    }

                    // 获取辅料信息
                    try {
                        Product product = productService.getProductById(materialId);
                        if (product != null) {
                            // 归一化相似度分数到0-1范围
                            float normalizedScore = Math.max(0f, Math.min(1f, score));
                            // 避免相似度分数为1.0，确保推荐结果有区分度
                            if (normalizedScore == 1.0f) {
                                normalizedScore = 0.99f;
                            }
                            product.setSimilarity(normalizedScore);
                            recommendedProducts.add(product);
                            log.debug("Added similar product: ID={}, Score={}, NormalizedScore={}, Name={}", 
                                    materialId, score, normalizedScore, product.getProductName());
                        }
                    } catch (Exception e) {
                        log.warn("Failed to get product information for ID {}: {}", materialId, e.getMessage());
                    }

                    // 达到目标数量后停止
                    if (recommendedProducts.size() >= topK) {
                        break;
                    }
                }
            } else {
                log.info("No similar materials found in Milvus");
            }

        } catch (Exception e) {
            log.error("Failed to search similar products: {}", e.getMessage(), e);
            // 当 Milvus 异常时，返回空列表，触发 fallback 机制
        }

        return recommendedProducts;
    }

    /**
     * 搜索相似辅料（使用文本和图片融合向量）
     */
    private List<Product> searchSimilarProductsByTextImage(List<List<Float>> vectors, Long excludeProductId, int topK) {
        List<Product> recommendedProducts = new ArrayList<>();

        try {
            // 使用内积计算相似度，适合向量相似度
            Map<Long, Float> similarMaterials = milvusService.getSimilarMaterials(TEXT_IMAGE_COLLECTION_NAME, vectors.get(0), topK + 1);

            if (similarMaterials != null && !similarMaterials.isEmpty()) {
                for (Map.Entry<Long, Float> entry : similarMaterials.entrySet()) {
                    Long materialId = entry.getKey();
                    Float score = entry.getValue();

                    // 跳过当前辅料
                    if (excludeProductId != null && materialId.equals(excludeProductId)) {
                        continue;
                    }

                    // 获取辅料信息
                    try {
                        Product product = productService.getProductById(materialId);
                        if (product != null) {
                            // 归一化相似度分数到0-1范围
                            float normalizedScore = Math.max(0f, Math.min(1f, score));
                            // 避免相似度分数为1.0，确保推荐结果有区分度
                            if (normalizedScore == 1.0f) {
                                normalizedScore = 0.99f;
                            }
                            product.setSimilarity(normalizedScore);
                            recommendedProducts.add(product);
                            log.debug("Added similar product (text-image): ID={}, Score={}, NormalizedScore={}, Name={}", 
                                    materialId, score, normalizedScore, product.getProductName());
                        }
                    } catch (Exception e) {
                        log.warn("Failed to get product information for ID {}: {}", materialId, e.getMessage());
                    }

                    // 达到目标数量后停止
                    if (recommendedProducts.size() >= topK) {
                        break;
                    }
                }
            } else {
                log.info("No similar materials found in Milvus for text-image vector");
            }

        } catch (Exception e) {
            log.error("Failed to search similar products by text-image: {}", e.getMessage(), e);
            // 当 Milvus 异常时，返回空列表，触发 fallback 机制
        }

        return recommendedProducts;
    }

    /**
     * 搜索相似辅料（使用多模态向量）
     */
    private List<Product> searchSimilarProductsByMultiModal(List<List<Float>> vectors, Long excludeProductId, int topK) {
        List<Product> recommendedProducts = new ArrayList<>();

        try {
            // 使用内积计算相似度，适合向量相似度
            Map<Long, Float> similarMaterials = milvusService.getSimilarMaterials(MULTI_MODAL_COLLECTION_NAME, vectors.get(0), topK + 1);

            if (similarMaterials != null && !similarMaterials.isEmpty()) {
                for (Map.Entry<Long, Float> entry : similarMaterials.entrySet()) {
                    Long materialId = entry.getKey();
                    Float score = entry.getValue();

                    // 跳过当前辅料
                    if (excludeProductId != null && materialId.equals(excludeProductId)) {
                        continue;
                    }

                    // 获取辅料信息
                    try {
                        Product product = productService.getProductById(materialId);
                        if (product != null) {
                            // 归一化相似度分数到0-1范围
                            float normalizedScore = Math.max(0f, Math.min(1f, score));
                            // 避免相似度分数为1.0，确保推荐结果有区分度
                            if (normalizedScore == 1.0f) {
                                normalizedScore = 0.99f;
                            }
                            product.setSimilarity(normalizedScore);
                            recommendedProducts.add(product);
                            log.debug("Added similar product (multi-modal): ID={}, Score={}, NormalizedScore={}, Name={}", 
                                    materialId, score, normalizedScore, product.getProductName());
                        }
                    } catch (Exception e) {
                        log.warn("Failed to get product information for ID {}: {}", materialId, e.getMessage());
                    }

                    // 达到目标数量后停止
                    if (recommendedProducts.size() >= topK) {
                        break;
                    }
                }
            } else {
                log.info("No similar materials found in Milvus for multi-modal vector");
            }

        } catch (Exception e) {
            log.error("Failed to search similar products by multi-modal: {}", e.getMessage(), e);
            // 当 Milvus 异常时，返回空列表，触发 fallback 机制
        }

        return recommendedProducts;
    }

    /**
     * 基于文本描述推荐相似辅料
     */
    @PostMapping("/recommend-by-text")
    public Result<List<Product>> recommendByText(@RequestParam("text") String text) {
        try {
            if (text == null || text.isEmpty()) {
                return Result.error("Text cannot be empty");
            }

            // 1. 文本向量化
            List<Float> textVector = multimodalEmbeddingService.embedText(text);
            log.info("Text vectorization successful, dimension: {}", textVector.size());

            // 2. 搜索相似辅料
            List<List<Float>> vectors = Collections.singletonList(textVector);
            List<Product> recommendedProducts = searchSimilarProductsByMultiModal(vectors, null, 5);

            // 3. 对推荐结果进行排序和过滤
            if (!recommendedProducts.isEmpty()) {
                // 按相似度分数降序排序
                recommendedProducts.sort((p1, p2) -> {
                    float score1 = p1.getSimilarity() != null ? p1.getSimilarity() : 0;
                    float score2 = p2.getSimilarity() != null ? p2.getSimilarity() : 0;
                    return Float.compare(score2, score1);
                });
                
                // 从系统配置中获取相似度阈值
                final float minSimilarityThreshold = systemConfigService.getFloatConfigValue("recommendation.similarity.threshold", 0.1f);
                recommendedProducts = recommendedProducts.stream()
                        .filter(p -> p.getSimilarity() != null && p.getSimilarity() >= minSimilarityThreshold)
                        .collect(java.util.stream.Collectors.toList());
                
                // 限制结果数量
                if (recommendedProducts.size() > 5) {
                    recommendedProducts = recommendedProducts.subList(0, 5);
                }
            }

            // 4. 处理结果
            if (recommendedProducts.isEmpty()) {
                log.info("No similar products found for text: {}", text);
            }

            return Result.success(recommendedProducts);

        } catch (Exception e) {
            log.error("Text-based recommendation failed: {}", e.getMessage(), e);
            return Result.error("推荐失败: " + e.getMessage());
        }
    }

    /**
     * 基于多模态（文本+图片）推荐相似辅料
     */
    @PostMapping("/recommend-by-multimodal")
    public Result<List<Product>> recommendByMultimodal(
            @RequestParam("text") String text,
            @RequestParam("file") MultipartFile file) {
        try {
            if (text == null || text.isEmpty()) {
                return Result.error("Text cannot be empty");
            }
            if (file == null || file.isEmpty()) {
                return Result.error("File cannot be empty");
            }

            // 1. 多模态向量化
            List<Float> multimodalVector = multimodalEmbeddingService.embedMultimodal(text, file);
            log.info("Multimodal vectorization successful, dimension: {}", multimodalVector.size());

            // 2. 搜索相似辅料
            List<List<Float>> vectors = Collections.singletonList(multimodalVector);
            List<Product> recommendedProducts = searchSimilarProductsByMultiModal(vectors, null, 5);

            // 3. 对推荐结果进行排序和过滤
            if (!recommendedProducts.isEmpty()) {
                // 按相似度分数降序排序
                recommendedProducts.sort((p1, p2) -> {
                    float score1 = p1.getSimilarity() != null ? p1.getSimilarity() : 0;
                    float score2 = p2.getSimilarity() != null ? p2.getSimilarity() : 0;
                    return Float.compare(score2, score1);
                });
                
                // 从系统配置中获取相似度阈值
                final float minSimilarityThreshold = systemConfigService.getFloatConfigValue("recommendation.similarity.threshold", 0.1f);
                recommendedProducts = recommendedProducts.stream()
                        .filter(p -> p.getSimilarity() != null && p.getSimilarity() >= minSimilarityThreshold)
                        .collect(java.util.stream.Collectors.toList());
                
                // 限制结果数量
                if (recommendedProducts.size() > 5) {
                    recommendedProducts = recommendedProducts.subList(0, 5);
                }
            }

            // 4. 处理结果
            if (recommendedProducts.isEmpty()) {
                log.info("No similar products found for multimodal input");
            }

            return Result.success(recommendedProducts);

        } catch (Exception e) {
            log.error("Multimodal recommendation failed", e);
            return Result.error("推荐失败: " + e.getMessage());
        }
    }

    /**
     * 基于协同过滤的个性化推荐
     * @param userId 用户ID
     * @return 推荐辅料列表
     */
    @GetMapping("/collaborative-recommend")
    public Result<List<Product>> collaborativeRecommend(@RequestParam Long userId) {
        try {
            log.info("Generating collaborative filtering recommendations for user: {}", userId);

            List<Product> recommendedProducts = new ArrayList<>();

            // 1. 基于协同过滤获取推荐
            List<Long> recommendedMaterialIds = userBehaviorService.getRecommendedMaterials(userId);

            if (recommendedMaterialIds != null && !recommendedMaterialIds.isEmpty()) {
                // 获取推荐辅料的详细信息
                for (Long materialId : recommendedMaterialIds) {
                    if (recommendedProducts.size() >= 10) break;
                    Product product = productService.getProductById(materialId);
                    if (product != null && product.getStatus() == 1) {
                        product.setSimilarity(1.0f);
                        recommendedProducts.add(product);
                    }
                }
            }

            // 2. 如果协同过滤结果不足，混合向量相似度推荐
            if (recommendedProducts.size() < 5) {
                List<Product> allProducts = productService.getAllProducts();
                if (allProducts != null && !allProducts.isEmpty()) {
                    Set<Long> existingIds = new HashSet<>();
                    for (Product p : recommendedProducts) {
                        existingIds.add(p.getId());
                    }

                    // 获取用户最近浏览/收藏的辅料
                    List<Long> userRecentMaterials = new ArrayList<>();
                    try {
                        List<Long> similarUsers = userBehaviorService.getSimilarUsers(userId);
                        if (!similarUsers.isEmpty()) {
                            userRecentMaterials = userBehaviorService.getRecommendedMaterials(userId);
                        }
                    } catch (Exception e) {
                        log.warn("Failed to get user behavior data: {}", e.getMessage());
                    }

                    // 随机补充推荐
                    List<Product> candidates = new ArrayList<>(allProducts);
                    candidates.removeIf(p -> existingIds.contains(p.getId()) || p.getStatus() != 1);
                    Collections.shuffle(candidates);

                    int needed = 5 - recommendedProducts.size();
                    for (Product p : candidates) {
                        if (needed <= 0) break;
                        p.setSimilarity(0.5f);
                        recommendedProducts.add(p);
                        needed--;
                    }
                }
            }

            log.info("Returning {} collaborative recommendations for user {}", recommendedProducts.size(), userId);
            return Result.success(recommendedProducts);

        } catch (Exception e) {
            log.error("Collaborative filtering recommendation failed", e);
            return Result.success(new ArrayList<>());
        }
    }

    /**
     * 记录用户行为
     * @param userId 用户ID
     * @param materialId 辅料ID
     * @param behaviorType 行为类型：browse, favorite, add_to_scheme, purchase
     * @return 操作结果
     */
    @PostMapping("/record-behavior")
    public Result<String> recordBehavior(
            @RequestParam Long userId,
            @RequestParam Long materialId,
            @RequestParam String behaviorType) {
        try {
            userBehaviorService.recordBehavior(userId, materialId, behaviorType);
            return Result.success("行为记录成功");
        } catch (Exception e) {
            log.error("Failed to record user behavior", e);
            return Result.error("记录失败: " + e.getMessage());
        }
    }
    
    /**
     * 基于风格推荐相似辅料
     */
    @PostMapping("/recommend-by-style")
    public Result<List<Product>> recommendByStyle(@RequestParam("style") String style) {
        try {
            if (style == null || style.isEmpty()) {
                return Result.error("风格描述不能为空");
            }

            // 1. 风格文本向量化
            List<Float> styleVector = textImageEmbeddingService.embedText(style);
            log.info("Style vectorization successful, dimension: {}", styleVector.size());

            // 2. 搜索相似辅料
            List<Product> recommendedProducts = searchSimilarProductsByField(MULTI_DIMENSION_COLLECTION_NAME, styleVector, null, 5, "style");

            // 3. 对推荐结果进行排序和过滤
            if (!recommendedProducts.isEmpty()) {
                // 按相似度分数降序排序
                recommendedProducts.sort((p1, p2) -> {
                    float score1 = p1.getSimilarity() != null ? p1.getSimilarity() : 0;
                    float score2 = p2.getSimilarity() != null ? p2.getSimilarity() : 0;
                    return Float.compare(score2, score1);
                });
                
                // 从系统配置中获取相似度阈值
                final float minSimilarityThreshold = systemConfigService.getFloatConfigValue("recommendation.similarity.threshold", 0.1f);
                recommendedProducts = recommendedProducts.stream()
                        .filter(p -> p.getSimilarity() != null && p.getSimilarity() >= minSimilarityThreshold)
                        .collect(java.util.stream.Collectors.toList());
                
                // 限制结果数量
                if (recommendedProducts.size() > 5) {
                    recommendedProducts = recommendedProducts.subList(0, 5);
                }
            }

            // 4. 处理结果
            if (recommendedProducts.isEmpty()) {
                log.info("No similar products found for style: {}", style);
            }

            return Result.success(recommendedProducts);

        } catch (Exception e) {
            log.error("Style-based recommendation failed: {}", e.getMessage(), e);
            return Result.error("推荐失败: " + e.getMessage());
        }
    }
    
    /**
     * 基于类型推荐相似辅料
     */
    @PostMapping("/recommend-by-type")
    public Result<List<Product>> recommendByType(@RequestParam("type") String type) {
        try {
            if (type == null || type.isEmpty()) {
                return Result.error("类型描述不能为空");
            }

            // 1. 类型文本向量化
            List<Float> typeVector = textImageEmbeddingService.embedText(type);
            log.info("Type vectorization successful, dimension: {}", typeVector.size());

            // 2. 搜索相似辅料
            List<Product> recommendedProducts = searchSimilarProductsByField(MULTI_DIMENSION_COLLECTION_NAME, typeVector, null, 5, "type");

            // 3. 对推荐结果进行排序和过滤
            if (!recommendedProducts.isEmpty()) {
                // 按相似度分数降序排序
                recommendedProducts.sort((p1, p2) -> {
                    float score1 = p1.getSimilarity() != null ? p1.getSimilarity() : 0;
                    float score2 = p2.getSimilarity() != null ? p2.getSimilarity() : 0;
                    return Float.compare(score2, score1);
                });
                
                // 从系统配置中获取相似度阈值
                final float minSimilarityThreshold = systemConfigService.getFloatConfigValue("recommendation.similarity.threshold", 0.1f);
                recommendedProducts = recommendedProducts.stream()
                        .filter(p -> p.getSimilarity() != null && p.getSimilarity() >= minSimilarityThreshold)
                        .collect(java.util.stream.Collectors.toList());
                
                // 限制结果数量
                if (recommendedProducts.size() > 5) {
                    recommendedProducts = recommendedProducts.subList(0, 5);
                }
            }

            // 4. 处理结果
            if (recommendedProducts.isEmpty()) {
                log.info("No similar products found for type: {}", type);
            }

            return Result.success(recommendedProducts);

        } catch (Exception e) {
            log.error("Type-based recommendation failed: {}", e.getMessage(), e);
            return Result.error("推荐失败: " + e.getMessage());
        }
    }
    
    /**
     * 基于图片推荐相似辅料（使用多维度集合）
     */
    @PostMapping("/recommend-by-image-dimension")
    public Result<List<Product>> recommendByImageDimension(@RequestParam("file") MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return Result.error("文件不能为空");
            }

            // 1. 图片向量化
            List<Float> imageVector = textImageEmbeddingService.embedImage(file);
            log.info("Image vectorization successful, dimension: {}", imageVector.size());

            // 2. 搜索相似辅料
            List<Product> recommendedProducts = searchSimilarProductsByField(MULTI_DIMENSION_COLLECTION_NAME, imageVector, null, 5, "image");

            // 3. 对推荐结果进行排序和过滤
            if (!recommendedProducts.isEmpty()) {
                // 按相似度分数降序排序
                recommendedProducts.sort((p1, p2) -> {
                    float score1 = p1.getSimilarity() != null ? p1.getSimilarity() : 0;
                    float score2 = p2.getSimilarity() != null ? p2.getSimilarity() : 0;
                    return Float.compare(score2, score1);
                });
                
                // 从系统配置中获取相似度阈值
                final float minSimilarityThreshold = systemConfigService.getFloatConfigValue("recommendation.similarity.threshold", 0.1f);
                recommendedProducts = recommendedProducts.stream()
                        .filter(p -> p.getSimilarity() != null && p.getSimilarity() >= minSimilarityThreshold)
                        .collect(java.util.stream.Collectors.toList());
                
                // 限制结果数量
                if (recommendedProducts.size() > 5) {
                    recommendedProducts = recommendedProducts.subList(0, 5);
                }
            }

            // 4. 处理结果
            if (recommendedProducts.isEmpty()) {
                log.info("No similar products found for image");
            }

            return Result.success(recommendedProducts);

        } catch (Exception e) {
            log.error("Image-based recommendation failed: {}", e.getMessage(), e);
            return Result.error("推荐失败: " + e.getMessage());
        }
    }
    
    /**
     * 基于指定字段搜索相似辅料（多维度检索）
     */
    private List<Product> searchSimilarProductsByField(String collectionName, List<Float> vector, Long excludeProductId, int topK, String fieldType) {
        List<Product> recommendedProducts = new ArrayList<>();

        try {
            // 检查集合是否存在
            if (!milvusService.collectionExists(collectionName)) {
                log.warn("Collection {} does not exist, creating it...", collectionName);
                milvusService.createMultiDimensionCollection(collectionName, MULTI_DIMENSION_VECTOR_DIMENSION, MetricType.IP);
            }

            Map<Long, Float> similarMaterials = null;
            
            // 根据字段类型选择不同的搜索方法
            switch (fieldType) {
                case "style":
                    similarMaterials = milvusService.getSimilarMaterialsByStyle(collectionName, vector, topK + 1);
                    break;
                case "type":
                    similarMaterials = milvusService.getSimilarMaterialsByType(collectionName, vector, topK + 1);
                    break;
                case "image":
                    similarMaterials = milvusService.getSimilarMaterialsByImage(collectionName, vector, topK + 1);
                    break;
                default:
                    log.error("Invalid field type: {}", fieldType);
                    return recommendedProducts;
            }

            for (Map.Entry<Long, Float> entry : similarMaterials.entrySet()) {
                Long materialId = entry.getKey();
                Float score = entry.getValue();

                // 跳过当前辅料
                if (excludeProductId != null && materialId.equals(excludeProductId)) {
                    continue;
                }

                // 获取辅料信息
                Product product = productService.getProductById(materialId);
                if (product != null) {
                    // 归一化相似度分数到0-1范围
                    float normalizedScore = Math.max(0f, Math.min(1f, score));
                    product.setSimilarity(normalizedScore);
                    recommendedProducts.add(product);
                    log.debug("Added similar product by {}: ID={}, Score={}, NormalizedScore={}, Name={}", 
                            fieldType, materialId, score, normalizedScore, product.getProductName());
                }

                // 达到目标数量后停止
                if (recommendedProducts.size() >= topK) {
                    break;
                }
            }

        } catch (Exception e) {
            log.error("Failed to search similar products by {}: {}", fieldType, e.getMessage(), e);
        }

        return recommendedProducts;
    }
}
