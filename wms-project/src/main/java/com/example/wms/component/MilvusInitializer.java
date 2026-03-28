package com.example.wms.component;

import com.example.wms.service.MilvusService;
import io.milvus.param.MetricType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Milvus初始化组件
 * 在应用启动时自动检查并创建Milvus collection
 */
@Slf4j
@Component
@Order(2) // 在MilvusClientConfig之后执行
public class MilvusInitializer implements ApplicationRunner {

    @Autowired
    private MilvusService milvusService;

    private static final String COLLECTION_NAME = "materials";
    private static final int VECTOR_DIMENSION = 2048; // 千问多模态向量维度
    
    private static final String TEXT_IMAGE_COLLECTION_NAME = "materials_text";
    private static final int TEXT_IMAGE_VECTOR_DIMENSION = 384; // 文本和图片融合向量维度
    
    private static final String MULTI_DIMENSION_COLLECTION_NAME = "materials_multi_dim";
    private static final int MULTI_DIMENSION_VECTOR_DIMENSION = 384; // 多维度向量维度
    
    private static final String MULTI_MODAL_COLLECTION_NAME = "materials_multi";
    private static final int MULTI_MODAL_VECTOR_DIMENSION = 1024; // 适配Milvus集合的1024维配置

    @Override
    public void run(ApplicationArguments args) {
        log.info("Initializing Milvus collection...");
        
        try {
            // 检查collection是否存在
            boolean exists = milvusService.collectionExists(COLLECTION_NAME);
            if (!exists) {
                log.info("Collection {} does not exist, creating it...", COLLECTION_NAME);
                
                // 创建collection
                milvusService.createCollection(COLLECTION_NAME, VECTOR_DIMENSION, MetricType.IP);
                
                log.info("Successfully created Milvus collection: {}", COLLECTION_NAME);
            } else {
                log.info("Milvus collection {} already exists", COLLECTION_NAME);
            }
            
            // 检查文本和图片融合collection是否存在
            boolean textImageExists = milvusService.collectionExists(TEXT_IMAGE_COLLECTION_NAME);
            if (!textImageExists) {
                log.info("Collection {} does not exist, creating it...", TEXT_IMAGE_COLLECTION_NAME);
                
                // 创建collection
                milvusService.createCollection(TEXT_IMAGE_COLLECTION_NAME, TEXT_IMAGE_VECTOR_DIMENSION, MetricType.IP);
                
                log.info("Successfully created Milvus collection: {}", TEXT_IMAGE_COLLECTION_NAME);
            } else {
                log.info("Milvus collection {} already exists", TEXT_IMAGE_COLLECTION_NAME);
            }
            
            // 为materials_text集合创建索引
            log.info("Creating index for materials_text collection...");
            milvusService.createIndex(TEXT_IMAGE_COLLECTION_NAME, MetricType.IP);
            log.info("Successfully created index for materials_text collection");
            
            // 检查多模态collection是否存在
            boolean multiModalExists = milvusService.collectionExists(MULTI_MODAL_COLLECTION_NAME);
            if (!multiModalExists) {
                log.info("Collection {} does not exist, creating it...", MULTI_MODAL_COLLECTION_NAME);
                
                // 创建collection
                milvusService.createCollection(MULTI_MODAL_COLLECTION_NAME, MULTI_MODAL_VECTOR_DIMENSION, MetricType.IP);
                
                log.info("Successfully created Milvus collection: {}", MULTI_MODAL_COLLECTION_NAME);
            } else {
                log.info("Milvus collection {} already exists", MULTI_MODAL_COLLECTION_NAME);
            }
            
            // 为materials_multi集合创建索引
            log.info("Creating index for materials_multi collection...");
            milvusService.createIndex(MULTI_MODAL_COLLECTION_NAME, MetricType.IP);
            log.info("Successfully created index for materials_multi collection");
        } catch (Exception e) {
            log.error("Failed to initialize Milvus collection: {}", e.getMessage(), e);
            log.warn("Milvus initialization failed, but application will continue to start. " +
                    "Vectorization features may not work properly.");
            // 不抛出异常，允许应用继续启动
        }
    }
}
