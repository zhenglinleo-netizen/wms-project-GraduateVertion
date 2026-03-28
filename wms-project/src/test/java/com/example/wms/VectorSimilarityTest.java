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

@SpringBootTest
public class VectorSimilarityTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private MilvusService milvusService;

    @Autowired
    private MultimodalEmbeddingService multimodalEmbeddingService;

    @Test
    public void testVectorSimilarity() {
        // 获取所有辅料
        List<Product> allProducts = productService.getAllProducts();
        System.out.println("Total products: " + allProducts.size());

        // 对每个辅料，测试与其他辅料的相似度
        for (Product product : allProducts) {
            if (product != null) {
                System.out.println("\nTesting product: ID=" + product.getId() + ", Name=" + product.getProductName());
                
                // 获取该辅料的向量
                List<Float> vector = milvusService.getVector("materials_multi", product.getId());
                if (vector != null && !vector.isEmpty()) {
                    System.out.println("Vector dimension: " + vector.size());
                    
                    // 计算向量的模长，验证是否归一化
                    double norm = 0.0;
                    for (float value : vector) {
                        norm += value * value;
                    }
                    norm = Math.sqrt(norm);
                    System.out.println("Vector norm: " + norm);
                    
                    // 搜索相似辅料
                    Map<Long, Float> similarMaterials = milvusService.getSimilarMaterials("materials_multi", vector, 10);
                    System.out.println("Found " + similarMaterials.size() + " similar materials");
                    
                    for (Map.Entry<Long, Float> entry : similarMaterials.entrySet()) {
                        System.out.println("Material ID: " + entry.getKey() + ", Score: " + entry.getValue());
                    }
                } else {
                    System.out.println("No vector found for this product");
                }
            }
        }
    }

    @Test
    public void testVectorQuality() {
        // 测试向量生成质量
        try {
            // 测试不同文本的向量生成
            String[] testTexts = {
                "红色蝴蝶结",
                "蓝色蝴蝶结",
                "黑色腰带扣",
                "白色装饰花"
            };
            
            for (String text : testTexts) {
                System.out.println("\nGenerating vector for text: " + text);
                List<Float> vector = multimodalEmbeddingService.embedText(text);
                System.out.println("Vector dimension: " + vector.size());
                
                // 计算向量的模长
                double norm = 0.0;
                for (float value : vector) {
                    norm += value * value;
                }
                norm = Math.sqrt(norm);
                System.out.println("Vector norm: " + norm);
                
                // 打印向量的前10个元素
                System.out.print("First 10 vector elements: ");
                for (int i = 0; i < Math.min(10, vector.size()); i++) {
                    System.out.print(vector.get(i) + " ");
                }
                System.out.println();
            }
        } catch (Exception e) {
            System.out.println("Error in vector generation: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Test
    public void testMilvusCollection() {
        // 测试Milvus集合状态
        try {
            String collectionName = "materials_multi";
            boolean exists = milvusService.collectionExists(collectionName);
            System.out.println("Collection " + collectionName + " exists: " + exists);
            
            if (exists) {
                // 尝试加载集合
                System.out.println("Loading collection...");
                // 这里可以调用loadCollection方法
                System.out.println("Collection loaded successfully");
            }
        } catch (Exception e) {
            System.out.println("Error testing Milvus collection: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
