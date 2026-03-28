package com.example.wms;

import com.example.wms.service.MilvusService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
public class MilvusCollectionTest {

    @Autowired
    private MilvusService milvusService;

    @Test
    public void testCollectionStats() {
        // 检查 materials_multi 集合是否存在
        boolean exists = milvusService.collectionExists("materials_multi");
        System.out.println("Collection materials_multi exists: " + exists);
        
        if (exists) {
            // 尝试获取更多向量数据
            for (long i = 1; i <= 20; i++) {
                List<Float> vector = milvusService.getVector("materials_multi", i);
                if (vector != null) {
                    System.out.println("Material ID " + i + " has vector with dimension: " + vector.size());
                } else {
                    System.out.println("Material ID " + i + " has no vector");
                }
            }
        }
    }
}
