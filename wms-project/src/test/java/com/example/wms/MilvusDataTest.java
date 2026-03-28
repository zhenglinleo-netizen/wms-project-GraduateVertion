package com.example.wms;

import com.example.wms.service.MilvusService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
public class MilvusDataTest {

    @Autowired
    private MilvusService milvusService;

    @Test
    public void testCollectionData() {
        // 检查集合是否存在
        boolean exists = milvusService.collectionExists("materials_multi");
        System.out.println("Collection materials_multi exists: " + exists);
        
        if (exists) {
            // 尝试获取一些向量数据
            for (long i = 1; i <= 5; i++) {
                List<Float> vector = milvusService.getVector("materials_multi", i);
                if (vector != null) {
                    System.out.println("Material ID " + i + " has vector with dimension: " + vector.size());
                    System.out.println("First 5 elements: " + vector.subList(0, Math.min(5, vector.size())));
                } else {
                    System.out.println("Material ID " + i + " has no vector");
                }
            }
        }
    }
}
