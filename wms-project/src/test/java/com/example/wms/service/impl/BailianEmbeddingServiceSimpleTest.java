package com.example.wms.service.impl;

import org.springframework.web.client.RestTemplate;

import java.util.List;

public class BailianEmbeddingServiceSimpleTest {

    public static void main(String[] args) {
        try {
            System.out.println("测试文本向量化功能...");
            
            // 创建BailianEmbeddingServiceImpl实例
            BailianEmbeddingServiceImpl bailianEmbeddingService = new BailianEmbeddingServiceImpl();
            
            // 服务已通过构造函数初始化
            
            // 测试文本
            String[] testTexts = {"尼龙织带", "工业松紧带"};
            
            for (String text : testTexts) {
                System.out.println("测试文本: " + text);
                List<Float> vector = bailianEmbeddingService.embedText(text);
                System.out.println("向量维度: " + vector.size());
                System.out.println("向量前10个值: " + vector.subList(0, Math.min(10, vector.size())));
                System.out.println("-----------------------------------");
            }
            
            System.out.println("文本向量化测试完成！");
        } catch (Exception e) {
            System.err.println("测试失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
