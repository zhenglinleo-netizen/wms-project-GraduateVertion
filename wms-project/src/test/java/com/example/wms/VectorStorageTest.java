package com.example.wms;

import com.example.wms.entity.Product;
import com.example.wms.service.MilvusService;
import com.example.wms.service.MultimodalEmbeddingService;
import com.example.wms.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class VectorStorageTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private MilvusService milvusService;

    @Autowired
    private MultimodalEmbeddingService multimodalEmbeddingService;

    @Test
    public void testVectorStorageForAllProducts() {
        // 获取所有辅料
        List<Product> allProducts = productService.getAllProducts();
        System.out.println("Total products: " + allProducts.size());

        // 检查每个辅料的向量是否存在
        int productsWithVectors = 0;
        int productsWithoutVectors = 0;

        for (Product product : allProducts) {
            if (product != null) {
                List<Float> vector = milvusService.getVector("materials_multi", product.getId());
                if (vector != null && !vector.isEmpty()) {
                    productsWithVectors++;
                    System.out.println("Product ID " + product.getId() + " has vector, dimension: " + vector.size());
                } else {
                    productsWithoutVectors++;
                    System.out.println("Product ID " + product.getId() + " has NO vector");
                    
                    // 尝试为没有向量的辅料生成并存储向量
                    try {
                        System.out.println("Attempting to generate vector for product ID " + product.getId() + ", name: " + product.getProductName());
                        
                        // 构建辅料信息
                        java.util.Map<String, Object> materialInfo = new java.util.HashMap<>();
                        materialInfo.put("auxiliaryName", product.getProductName());
                        materialInfo.put("type", product.getType());
                        materialInfo.put("style", product.getStyle());
                        
                        // 生成向量
                        List<Float> generatedVector = multimodalEmbeddingService.embedMaterial(materialInfo, null);
                        System.out.println("Generated vector dimension: " + generatedVector.size());
                        
                        // 存储向量
                        List<List<Float>> vectors = new java.util.ArrayList<>();
                        vectors.add(generatedVector);
                        List<Long> ids = new java.util.ArrayList<>();
                        ids.add(product.getId());
                        
                        milvusService.insert("materials_multi", null, vectors, ids);
                        System.out.println("Successfully stored vector for product ID " + product.getId());
                        
                        // 验证向量是否存储成功
                        List<Float> storedVector = milvusService.getVector("materials_multi", product.getId());
                        if (storedVector != null && !storedVector.isEmpty()) {
                            System.out.println("Verified: Product ID " + product.getId() + " now has vector");
                        } else {
                            System.out.println("Failed: Product ID " + product.getId() + " still has no vector");
                        }
                    } catch (Exception e) {
                        System.out.println("Error generating vector for product ID " + product.getId() + ": " + e.getMessage());
                    }
                }
            }
        }

        System.out.println("Products with vectors: " + productsWithVectors);
        System.out.println("Products without vectors: " + productsWithoutVectors);
    }

    @Test
    public void testSimilaritySearch() {
        // 测试相似辅料搜索
        try {
            // 使用ID为5的辅料作为查询向量（已知它有向量）
            List<Float> queryVector = milvusService.getVector("materials_multi", 5L);
            if (queryVector != null && !queryVector.isEmpty()) {
                System.out.println("Query vector dimension: " + queryVector.size());
                
                // 搜索相似辅料
                Map<Long, Float> similarMaterials = milvusService.getSimilarMaterials("materials_multi", queryVector, 10);
                System.out.println("Found " + similarMaterials.size() + " similar materials");
                
                for (Map.Entry<Long, Float> entry : similarMaterials.entrySet()) {
                    System.out.println("Material ID: " + entry.getKey() + ", Score: " + entry.getValue());
                }
            } else {
                System.out.println("No vector found for product ID 5");
            }
        } catch (Exception e) {
            System.out.println("Error in similarity search: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Test
    public void testVectorGeneration() {
        // 测试向量生成功能
        try {
            // 测试文本向量生成
            List<Float> textVector = multimodalEmbeddingService.embedText("红色蝴蝶结");
            System.out.println("Text vector dimension: " + textVector.size());
            
            // 测试简单的材料向量生成
            java.util.Map<String, Object> materialInfo = new java.util.HashMap<>();
            materialInfo.put("auxiliaryName", "测试辅料");
            materialInfo.put("type", "装饰");
            materialInfo.put("style", "现代");
            
            List<Float> materialVector = multimodalEmbeddingService.embedMaterial(materialInfo, null);
            System.out.println("Material vector dimension: " + materialVector.size());
            
        } catch (Exception e) {
            System.out.println("Error in vector generation: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
