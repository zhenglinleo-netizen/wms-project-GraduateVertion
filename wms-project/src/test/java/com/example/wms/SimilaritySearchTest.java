package com.example.wms;

import com.example.wms.service.MilvusService;
import com.example.wms.service.MultimodalEmbeddingService;
import com.example.wms.service.ProductService;
import com.example.wms.service.impl.MilvusServiceImpl;
import com.example.wms.service.impl.MultimodalEmbeddingServiceImpl;
import com.example.wms.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;

@SpringBootTest
public class SimilaritySearchTest {

    @Autowired
    private MultimodalEmbeddingService multimodalEmbeddingService;

    @Autowired
    private MilvusService milvusService;

    @Autowired
    private ProductService productService;

    @Test
    public void testTextEmbedding() throws Exception {
        // 测试文本向量化
        String text = "红色蝴蝶结";
        List<Float> textVector = multimodalEmbeddingService.embedText(text);
        System.out.println("Text vector dimension: " + textVector.size());
        System.out.println("Text vector first 10 elements: " + textVector.subList(0, Math.min(10, textVector.size())));
    }

    @Test
    public void testMilvusSearch() throws Exception {
        // 测试 Milvus 搜索
        String text = "红色蝴蝶结";
        List<Float> textVector = multimodalEmbeddingService.embedText(text);
        
        String collectionName = "materials_multi";
        int topK = 10;
        
        Map<Long, Float> similarMaterials = milvusService.getSimilarMaterials(collectionName, textVector, topK);
        System.out.println("Found " + similarMaterials.size() + " similar materials");
        
        for (Map.Entry<Long, Float> entry : similarMaterials.entrySet()) {
            System.out.println("Material ID: " + entry.getKey() + ", Score: " + entry.getValue());
        }
    }

    @Test
    public void testCollectionExists() {
        // 测试集合是否存在
        String collectionName = "materials_multi";
        boolean exists = milvusService.collectionExists(collectionName);
        System.out.println("Collection " + collectionName + " exists: " + exists);
    }
}
