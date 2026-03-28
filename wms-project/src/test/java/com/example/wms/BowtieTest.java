package com.example.wms;

import com.example.wms.entity.Product;
import com.example.wms.service.ProductService;
import com.example.wms.service.MilvusService;
import com.example.wms.service.TextImageEmbeddingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SpringBootTest
public class BowtieTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private MilvusService milvusService;

    @Autowired
    private TextImageEmbeddingService textImageEmbeddingService;

    @Test
    public void testBowtieRecommendation() throws Exception {
        // 1. 检查是否已有蝴蝶结辅料数据
        List<Product> allProducts = productService.getAllProducts();
        System.out.println("当前辅料数量: " + allProducts.size());
        
        boolean hasBowtie = false;
        for (Product product : allProducts) {
            if (product.getProductName().contains("蝴蝶结")) {
                hasBowtie = true;
                System.out.println("已存在蝴蝶结辅料: " + product.getProductName());
            }
        }

        // 2. 如果没有蝴蝶结辅料，添加一些
        if (!hasBowtie) {
            System.out.println("添加蝴蝶结辅料数据...");
            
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
            System.out.println("添加红色蝴蝶结辅料成功");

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
            System.out.println("添加蓝色蝴蝶结辅料成功");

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
            System.out.println("添加粉色蝴蝶结辅料成功");
        }

        // 3. 测试蝴蝶结辅料的向量数据存储
        System.out.println("测试蝴蝶结辅料的向量数据存储...");
        allProducts = productService.getAllProducts();
        for (Product product : allProducts) {
            if (product.getProductName().contains("蝴蝶结")) {
                System.out.println("处理蝴蝶结辅料: " + product.getProductName());
                
                // 生成文本向量
                Map<String, Object> materialInfo = new HashMap<>();
                materialInfo.put("productName", product.getProductName());
                materialInfo.put("color", product.getColor());
                materialInfo.put("specificType", product.getType());
                materialInfo.put("style", product.getStyle());
                
                try {
                    List<Float> vector = textImageEmbeddingService.embedText(product.getProductName() + " " + product.getColor() + " " + product.getType() + " " + product.getStyle());
                    System.out.println("生成向量维度: " + vector.size());
                    
                    // 存储向量到Milvus
                    List<List<Float>> vectors = Arrays.asList(vector);
                    List<Long> ids = Arrays.asList(product.getId());
                    milvusService.insert("materials_text", null, vectors, ids);
                    System.out.println("向量存储成功: " + product.getProductName());
                } catch (Exception e) {
                    System.err.println("向量存储失败: " + e.getMessage());
                }
            }
        }

        // 4. 测试推荐逻辑
        System.out.println("测试蝴蝶结辅料的推荐逻辑...");
        for (Product product : allProducts) {
            if (product.getProductName().contains("蝴蝶结")) {
                System.out.println("测试推荐: " + product.getProductName());
                
                try {
                    // 获取向量
                    List<Float> vector = milvusService.getVector("materials_text", product.getId());
                    if (vector != null) {
                        System.out.println("获取向量成功，维度: " + vector.size());
                        
                        // 搜索相似辅料
                        Map<Long, Float> similarMaterials = milvusService.getSimilarMaterials("materials_text", vector, 5);
                        System.out.println("找到相似辅料数量: " + similarMaterials.size());
                        
                        for (Map.Entry<Long, Float> entry : similarMaterials.entrySet()) {
                            Product similarProduct = productService.getProductById(entry.getKey());
                            if (similarProduct != null) {
                                System.out.println("相似辅料: " + similarProduct.getProductName() + "，相似度: " + entry.getValue());
                            }
                        }
                    } else {
                        System.out.println("未找到向量数据");
                    }
                } catch (Exception e) {
                    System.err.println("推荐测试失败: " + e.getMessage());
                }
            }
        }
    }
}
