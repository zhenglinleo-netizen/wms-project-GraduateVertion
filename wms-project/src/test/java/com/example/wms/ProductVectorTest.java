package com.example.wms;

import com.example.wms.entity.Product;
import com.example.wms.service.MilvusService;
import com.example.wms.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
public class ProductVectorTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private MilvusService milvusService;

    @Test
    public void testProductVectorStorage() {
        // 测试辅料向量存储
        try {
            // 获取所有辅料
            List<Product> allProducts = productService.getAllProducts();
            System.out.println("Total products: " + allProducts.size());

            for (Product product : allProducts) {
                if (product != null) {
                    System.out.println("\nProduct: ID=" + product.getId() + ", Name=" + product.getProductName());
                    
                    // 获取向量
                    List<Float> vector = milvusService.getVector("materials_multi", product.getId());
                    if (vector != null && !vector.isEmpty()) {
                        System.out.println("Vector dimension: " + vector.size());
                        System.out.println("Vector norm: " + calculateNorm(vector));
                        System.out.println("Is zero vector: " + isZeroVector(vector));
                        
                        // 打印向量的前10个元素
                        System.out.print("Vector first 10 elements: ");
                        for (int i = 0; i < Math.min(10, vector.size()); i++) {
                            System.out.print(vector.get(i) + " ");
                        }
                        System.out.println();
                    } else {
                        System.out.println("No vector found");
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Error in product vector test: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Test
    public void testVectorRegeneration() {
        // 尝试重新生成所有辅料的向量
        try {
            List<Product> allProducts = productService.getAllProducts();
            System.out.println("Total products: " + allProducts.size());

            for (Product product : allProducts) {
                if (product != null) {
                    System.out.println("\nRegenerating vector for product: ID=" + product.getId() + ", Name=" + product.getProductName());
                    
                    // 重新保存产品，触发向量生成
                    try {
                        productService.updateProduct(product);
                        System.out.println("Product updated successfully");
                        
                        // 检查向量是否生成
                        List<Float> vector = milvusService.getVector("materials_multi", product.getId());
                        if (vector != null && !vector.isEmpty()) {
                            System.out.println("Vector generated: dimension=" + vector.size() + ", norm=" + calculateNorm(vector) + ", isZero=" + isZeroVector(vector));
                        } else {
                            System.out.println("No vector generated");
                        }
                    } catch (Exception e) {
                        System.out.println("Error updating product: " + e.getMessage());
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Error in vector regeneration test: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private double calculateNorm(List<Float> vector) {
        double norm = 0.0;
        for (float value : vector) {
            norm += value * value;
        }
        return Math.sqrt(norm);
    }

    private boolean isZeroVector(List<Float> vector) {
        for (float value : vector) {
            if (Math.abs(value) > 1e-6) {
                return false;
            }
        }
        return true;
    }
}
