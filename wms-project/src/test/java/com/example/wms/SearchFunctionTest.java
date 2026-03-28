package com.example.wms;

import com.example.wms.service.MilvusService;
import com.example.wms.service.MultimodalEmbeddingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;

@SpringBootTest
public class SearchFunctionTest {

    @Autowired
    private MultimodalEmbeddingService multimodalEmbeddingService;

    @Autowired
    private MilvusService milvusService;

    @Test
    public void testTextSearch() throws Exception {
        // 测试文本搜索
        String testText = "红色蝴蝶结辅料";
        List<Float> textVector = multimodalEmbeddingService.embedText(testText);
        
        System.out.println("Text vector dimension: " + textVector.size());
        System.out.println("Text vector first 10 elements: " + textVector.subList(0, 10));
        
        // 搜索相似辅料
        Map<Long, Float> similarMaterials = milvusService.getSimilarMaterials("materials_multi", textVector, 10);
        
        System.out.println("Found " + similarMaterials.size() + " similar materials for text: " + testText);
        for (Map.Entry<Long, Float> entry : similarMaterials.entrySet()) {
            System.out.println("Material ID: " + entry.getKey() + ", Similarity: " + entry.getValue());
        }
    }

    @Test
    public void testSearchParameters() {
        // 检查集合是否存在
        boolean exists = milvusService.collectionExists("materials_multi");
        System.out.println("Collection materials_multi exists: " + exists);
    }
}
