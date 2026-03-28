package com.example.wms;

import com.example.wms.entity.Product;
import com.example.wms.service.MilvusService;
import com.example.wms.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
public class VectorContentTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private MilvusService milvusService;

    @Test
    public void testVectorContent() {
        // 获取所有辅料
        List<Product> allProducts = productService.getAllProducts();
        System.out.println("Total products: " + allProducts.size());

        // 检查每个辅料的向量内容
        for (Product product : allProducts) {
            if (product != null) {
                System.out.println("\nProduct: ID=" + product.getId() + ", Name=" + product.getProductName());
                
                // 获取向量
                List<Float> vector = milvusService.getVector("materials_multi", product.getId());
                if (vector != null && !vector.isEmpty()) {
                    System.out.println("Vector dimension: " + vector.size());
                    
                    // 计算向量的模长
                    double norm = 0.0;
                    for (float value : vector) {
                        norm += value * value;
                    }
                    norm = Math.sqrt(norm);
                    System.out.println("Vector norm: " + norm);
                    
                    // 检查向量是否为零向量
                    boolean isZeroVector = true;
                    for (float value : vector) {
                        if (Math.abs(value) > 1e-6) {
                            isZeroVector = false;
                            break;
                        }
                    }
                    System.out.println("Is zero vector: " + isZeroVector);
                    
                    // 打印向量的前20个元素
                    System.out.print("First 20 vector elements: ");
                    for (int i = 0; i < Math.min(20, vector.size()); i++) {
                        System.out.print(vector.get(i) + " ");
                    }
                    System.out.println();
                    
                    // 计算向量的平均值和标准差
                    double sum = 0.0;
                    for (float value : vector) {
                        sum += value;
                    }
                    double avg = sum / vector.size();
                    System.out.println("Vector average: " + avg);
                    
                    double variance = 0.0;
                    for (float value : vector) {
                        variance += Math.pow(value - avg, 2);
                    }
                    variance /= vector.size();
                    double stdDev = Math.sqrt(variance);
                    System.out.println("Vector standard deviation: " + stdDev);
                } else {
                    System.out.println("No vector found");
                }
            }
        }
    }

    @Test
    public void testVectorComparison() {
        // 比较不同辅料的向量
        List<Product> allProducts = productService.getAllProducts();
        if (allProducts.size() >= 2) {
            System.out.println("\nComparing vectors of first two products:");
            
            Product product1 = allProducts.get(0);
            Product product2 = allProducts.get(1);
            
            System.out.println("Product 1: ID=" + product1.getId() + ", Name=" + product1.getProductName());
            System.out.println("Product 2: ID=" + product2.getId() + ", Name=" + product2.getProductName());
            
            List<Float> vector1 = milvusService.getVector("materials_multi", product1.getId());
            List<Float> vector2 = milvusService.getVector("materials_multi", product2.getId());
            
            if (vector1 != null && vector2 != null) {
                // 计算向量之间的内积
                double dotProduct = 0.0;
                for (int i = 0; i < Math.min(vector1.size(), vector2.size()); i++) {
                    dotProduct += vector1.get(i) * vector2.get(i);
                }
                System.out.println("Dot product: " + dotProduct);
                
                // 计算向量之间的欧氏距离
                double euclideanDistance = 0.0;
                for (int i = 0; i < Math.min(vector1.size(), vector2.size()); i++) {
                    euclideanDistance += Math.pow(vector1.get(i) - vector2.get(i), 2);
                }
                euclideanDistance = Math.sqrt(euclideanDistance);
                System.out.println("Euclidean distance: " + euclideanDistance);
            }
        }
    }
}
