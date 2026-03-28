package com.example.wms.service.impl;

import com.example.wms.service.TextImageEmbeddingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import io.milvus.client.MilvusServiceClient;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@SpringBootTest
public class BailianEmbeddingServiceTest {

    @Autowired
    private TextImageEmbeddingService textImageEmbeddingService;

    // 模拟Milvus客户端，避免Protobuf版本冲突
    @MockBean
    private MilvusServiceClient milvusServiceClient;

    @Test
    public void testTextEmbedding() throws Exception {
        // 测试文本向量化
        String text = "测试文本向量化功能";
        List<Float> vector = textImageEmbeddingService.embedText(text);
        System.out.println("文本向量化结果：");
        System.out.println("向量维度：" + vector.size());
        System.out.println("向量前10个值：" + vector.subList(0, Math.min(10, vector.size())));
        assert vector.size() == 1024 : "向量维度应该为1024";
    }

    @Test
    public void testMaterialEmbedding() throws Exception {
        // 测试辅料向量化
        Map<String, Object> materialInfo = new HashMap<>();
        materialInfo.put("productName", "测试辅料");
        materialInfo.put("specificType", "面料");
        materialInfo.put("style", "现代简约");
        
        // 测试无图片的情况
        List<Float> vector = textImageEmbeddingService.embedMaterial(materialInfo, null);
        System.out.println("辅料向量化结果（无图片）：");
        System.out.println("向量维度：" + vector.size());
        System.out.println("向量前10个值：" + vector.subList(0, Math.min(10, vector.size())));
        assert vector.size() == 1024 : "向量维度应该为1024";
    }
}
