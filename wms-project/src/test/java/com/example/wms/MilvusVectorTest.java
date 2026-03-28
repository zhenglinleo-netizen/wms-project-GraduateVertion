package com.example.wms;

import com.example.wms.service.MilvusService;
import com.example.wms.service.MultimodalEmbeddingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

@SpringBootTest
public class MilvusVectorTest {

    @Autowired
    private MilvusService milvusService;

    @Autowired
    private MultimodalEmbeddingService multimodalEmbeddingService;

    @Test
    public void testVectorStorageAndRetrieval() {
        // 测试向量存储和读取
        try {
            // 生成一个测试向量
            List<Float> testVector = multimodalEmbeddingService.embedText("测试向量");
            System.out.println("Original vector dimension: " + testVector.size());
            System.out.println("Original vector norm: " + calculateNorm(testVector));
            System.out.println("Is original vector zero: " + isZeroVector(testVector));
            
            // 打印向量的前10个元素
            System.out.print("Original vector first 10 elements: ");
            for (int i = 0; i < Math.min(10, testVector.size()); i++) {
                System.out.print(testVector.get(i) + " ");
            }
            System.out.println();

            // 准备存储数据
            List<List<Float>> vectors = new ArrayList<>();
            vectors.add(testVector);
            List<Long> ids = new ArrayList<>();
            ids.add(999L); // 使用一个临时ID

            // 存储向量
            System.out.println("\nStoring vector to Milvus...");
            milvusService.insert("materials_multi", null, vectors, ids);
            System.out.println("Vector stored successfully");

            // 读取向量
            System.out.println("\nRetrieving vector from Milvus...");
            List<Float> retrievedVector = milvusService.getVector("materials_multi", 999L);
            System.out.println("Retrieved vector dimension: " + retrievedVector.size());
            System.out.println("Retrieved vector norm: " + calculateNorm(retrievedVector));
            System.out.println("Is retrieved vector zero: " + isZeroVector(retrievedVector));
            
            // 打印读取到的向量的前10个元素
            System.out.print("Retrieved vector first 10 elements: ");
            for (int i = 0; i < Math.min(10, retrievedVector.size()); i++) {
                System.out.print(retrievedVector.get(i) + " ");
            }
            System.out.println();

            // 比较原始向量和读取到的向量
            if (testVector.size() == retrievedVector.size()) {
                double difference = 0.0;
                for (int i = 0; i < testVector.size(); i++) {
                    difference += Math.abs(testVector.get(i) - retrievedVector.get(i));
                }
                System.out.println("\nAverage difference: " + (difference / testVector.size()));
                System.out.println("Total difference: " + difference);
            }

        } catch (Exception e) {
            System.out.println("Error in vector storage test: " + e.getMessage());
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
