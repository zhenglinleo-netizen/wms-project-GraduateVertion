package com.example.wms.controller;

import com.example.wms.common.Result;
import com.example.wms.entity.Product;
import com.example.wms.service.ProductService;
import com.example.wms.service.MilvusService;
import com.example.wms.service.TextImageEmbeddingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/test/bowtie")
public class BowtieTestController {

    @Autowired
    private ProductService productService;

    @Autowired
    private MilvusService milvusService;

    @Autowired
    private TextImageEmbeddingService textImageEmbeddingService;

    @GetMapping("/init")
    public Result<String> initBowtieData() {
        try {
            // 1. 检查是否已有蝴蝶结辅料数据
            List<Product> allProducts = productService.getAllProducts();
            boolean hasBowtie = false;
            for (Product product : allProducts) {
                if (product.getProductName().contains("蝴蝶结")) {
                    hasBowtie = true;
                    break;
                }
            }

            // 2. 如果没有蝴蝶结辅料，添加一些
            if (!hasBowtie) {
                // 添加红色蝴蝶结
                Product redBowtie = new Product();
                redBowtie.setProductCode("BT-001");
                redBowtie.setProductName("红色蝴蝶结辅料");
                redBowtie.setCategory("辅料");
                redBowtie.setType("蝴蝶结");
                redBowtie.setMaterial("丝带");
                redBowtie.setColor("红色");
                redBowtie.setStyle("华丽");
                redBowtie.setSpecification("10cm");
                redBowtie.setUnit("个");
                redBowtie.setPrice(new BigDecimal(5.00));
                redBowtie.setDescription("高质量红色蝴蝶结辅料，适合各种服装装饰");
                redBowtie.setStatus(1);
                productService.saveProduct(redBowtie);

                // 添加蓝色蝴蝶结
                Product blueBowtie = new Product();
                blueBowtie.setProductCode("BT-002");
                blueBowtie.setProductName("蓝色蝴蝶结辅料");
                blueBowtie.setCategory("辅料");
                blueBowtie.setType("蝴蝶结");
                blueBowtie.setMaterial("丝带");
                blueBowtie.setColor("蓝色");
                blueBowtie.setStyle("简约");
                blueBowtie.setSpecification("8cm");
                blueBowtie.setUnit("个");
                blueBowtie.setPrice(new BigDecimal(4.50));
                blueBowtie.setDescription("优雅蓝色蝴蝶结辅料，适合休闲服装");
                blueBowtie.setStatus(1);
                productService.saveProduct(blueBowtie);

                // 添加粉色蝴蝶结
                Product pinkBowtie = new Product();
                pinkBowtie.setProductCode("BT-003");
                pinkBowtie.setProductName("粉色蝴蝶结辅料");
                pinkBowtie.setCategory("辅料");
                pinkBowtie.setType("蝴蝶结");
                pinkBowtie.setMaterial("丝绸");
                pinkBowtie.setColor("粉色");
                pinkBowtie.setStyle("可爱");
                pinkBowtie.setSpecification("12cm");
                pinkBowtie.setUnit("个");
                pinkBowtie.setPrice(new BigDecimal(6.00));
                pinkBowtie.setDescription("精致粉色蝴蝶结辅料，适合儿童服装");
                pinkBowtie.setStatus(1);
                productService.saveProduct(pinkBowtie);

                return Result.success("蝴蝶结辅料数据初始化成功");
            } else {
                return Result.success("蝴蝶结辅料数据已存在");
            }
        } catch (Exception e) {
            return Result.error("初始化失败: " + e.getMessage());
        }
    }

    @GetMapping("/vector")
    public Result<String> testVectorStorage() {
        try {
            // 测试蝴蝶结辅料的向量数据存储
            List<Product> allProducts = productService.getAllProducts();
            for (Product product : allProducts) {
                if (product.getProductName().contains("蝴蝶结")) {
                    // 生成文本向量
                    List<Float> vector = textImageEmbeddingService.embedText(
                            product.getProductName() + " " + product.getColor() + " " + product.getType() + " " + product.getStyle()
                    );

                    // 存储向量到Milvus
                    List<List<Float>> vectors = new java.util.ArrayList<>();
                    vectors.add(vector);
                    List<Long> ids = new java.util.ArrayList<>();
                    ids.add(product.getId());
                    milvusService.insert("materials_text", null, vectors, ids);
                }
            }
            return Result.success("蝴蝶结辅料向量存储成功");
        } catch (Exception e) {
            return Result.error("向量存储失败: " + e.getMessage());
        }
    }

    @GetMapping("/recommend")
    public Result<List<Product>> testRecommendation() {
        try {
            // 测试蝴蝶结辅料的推荐逻辑
            List<Product> allProducts = productService.getAllProducts();
            for (Product product : allProducts) {
                if (product.getProductName().contains("蝴蝶结")) {
                    // 获取向量
                    List<Float> vector = milvusService.getVector("materials_text", product.getId());
                    if (vector != null) {
                        // 搜索相似辅料
                        Map<Long, Float> similarMaterials = milvusService.getSimilarMaterials("materials_text", vector, 5);
                        
                        // 构建推荐结果
                        List<Product> recommendedProducts = new java.util.ArrayList<>();
                        for (Map.Entry<Long, Float> entry : similarMaterials.entrySet()) {
                            Product similarProduct = productService.getProductById(entry.getKey());
                            if (similarProduct != null) {
                                similarProduct.setSimilarity(entry.getValue());
                                recommendedProducts.add(similarProduct);
                            }
                        }
                        return Result.success(recommendedProducts);
                    }
                }
            }
            return Result.success(new java.util.ArrayList<>());
        } catch (Exception e) {
            return Result.error("推荐测试失败: " + e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result<List<Product>> getBowtieList() {
        try {
            // 获取所有蝴蝶结辅料
            List<Product> allProducts = productService.getAllProducts();
            List<Product> bowtieProducts = new java.util.ArrayList<>();
            for (Product product : allProducts) {
                if (product.getProductName().contains("蝴蝶结")) {
                    bowtieProducts.add(product);
                }
            }
            return Result.success(bowtieProducts);
        } catch (Exception e) {
            return Result.error("获取蝴蝶结辅料列表失败: " + e.getMessage());
        }
    }
}
