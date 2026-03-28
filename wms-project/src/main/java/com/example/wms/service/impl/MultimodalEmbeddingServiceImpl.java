package com.example.wms.service.impl;

import com.example.wms.service.MultimodalEmbeddingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 多模态向量化服务实现
 * 基于CLIP-as-service，提供本地fallback实现
 */
@Slf4j
@Service
public class MultimodalEmbeddingServiceImpl implements MultimodalEmbeddingService {

    private static final int VECTOR_DIMENSION = 1024; // 适配Milvus集合的1024维配置

    @Autowired
    private BailianApiClient bailianApiClient;

    @Override
    public List<Float> embedText(String text) throws Exception {
        log.info("开始使用千问百炼API进行文本向量化...");
        // 只使用千问百炼API，不使用本地fallback
        List<Float> vector = bailianApiClient.embedText(text);
        if (vector != null && !vector.isEmpty()) {
            log.info("千问百炼API文本向量化成功，向量维度: {}", vector.size());
            return ensureVectorDimension(vector, VECTOR_DIMENSION);
        } else {
            log.error("千问百炼API文本向量化返回空向量");
            throw new Exception("文本向量化失败，千问百炼API返回空向量");
        }
    }

    @Override
    public List<Float> embedImage(MultipartFile file) throws Exception {
        log.info("开始使用千问百炼API进行图片向量化...");
        // 只使用千问百炼API，不使用本地fallback
        List<Float> vector = bailianApiClient.embedImage(file);
        if (vector != null && !vector.isEmpty()) {
            log.info("千问百炼API图片向量化成功，向量维度: {}", vector.size());
            return ensureVectorDimension(vector, VECTOR_DIMENSION);
        } else {
            log.error("千问百炼API图片向量化返回空向量");
            throw new Exception("图片向量化失败，千问百炼API返回空向量");
        }
    }

    @Override
    public List<Float> embedMultimodal(String text, MultipartFile file) throws Exception {
        log.info("开始使用千问百炼API进行多模态向量化...");
        // 只使用千问百炼API，不使用本地fallback
        List<Float> vector = bailianApiClient.embedMultimodal(text, file);
        if (vector != null && !vector.isEmpty()) {
            log.info("千问百炼API多模态向量化成功，向量维度: {}", vector.size());
            return ensureVectorDimension(vector, VECTOR_DIMENSION);
        } else {
            log.error("千问百炼API多模态向量化返回空向量");
            throw new Exception("多模态向量化失败，千问百炼API返回空向量");
        }
    }

    @Override
    public List<Float> embedMaterial(Map<String, Object> materialInfo, MultipartFile imageFile) throws Exception {
        log.info("开始进行辅料多模态向量化...");
        
        // 构建文本内容
        StringBuilder textBuilder = new StringBuilder();
        if (materialInfo != null) {
            textBuilder.append(materialInfo.getOrDefault("productName", materialInfo.getOrDefault("auxiliaryName", materialInfo.getOrDefault("name", ""))));
            textBuilder.append(" ");
            textBuilder.append(materialInfo.getOrDefault("specificType", materialInfo.getOrDefault("type", "")));
            textBuilder.append(" ");
            textBuilder.append(materialInfo.getOrDefault("style", ""));
        }
        String text = textBuilder.toString();
        
        // 生成多模态向量
        List<Float> multiModalVector;
        
        if (imageFile != null && !imageFile.isEmpty()) {
            // 多模态向量化（文本+图片）
            multiModalVector = embedMultimodal(text, imageFile);
        } else {
            // 仅文本向量化
            multiModalVector = embedText(text);
        }
        
        // 确保向量维度为1024
        multiModalVector = ensureVectorDimension(multiModalVector, VECTOR_DIMENSION);
        
        // 检查向量质量
        if (!checkVectorQuality(multiModalVector)) {
            log.warn("向量质量检查失败，但继续使用生成的向量");
            // 即使质量检查失败，也使用生成的向量
            // 因为归一化后的向量方差可能会小于阈值
        }
        
        log.info("辅料多模态向量化完成，向量维度: {}", multiModalVector.size());
        return multiModalVector;
    }

    /**
     * 确保向量维度为指定值
     * @param vector 原始向量
     * @param targetDimension 目标维度
     * @return 调整后的向量
     */
    private List<Float> ensureVectorDimension(List<Float> vector, int targetDimension) {
        if (vector.size() == targetDimension) {
            return normalizeVector(vector);
        }
        
        List<Float> result = new ArrayList<>(targetDimension);
        
        if (vector.size() < targetDimension) {
            // 如果向量维度小于目标维度，复制原始向量并使用零填充
            result.addAll(vector);
            for (int i = vector.size(); i < targetDimension; i++) {
                result.add(0.0f);
            }
        } else {
            // 如果向量维度大于目标维度，取前targetDimension个元素
            result.addAll(vector.subList(0, targetDimension));
        }
        
        log.info("向量维度调整: 从 {} 调整到 {}", vector.size(), result.size());
        return normalizeVector(result);
    }
    
    /**
     * 归一化向量，确保模长为1
     * @param vector 原始向量
     * @return 归一化后的向量
     */
    private List<Float> normalizeVector(List<Float> vector) {
        float norm = 0.0f;
        for (float value : vector) {
            norm += value * value;
        }
        norm = (float) Math.sqrt(norm);
        
        if (norm == 0) {
            return vector;
        }
        
        List<Float> normalized = new ArrayList<>(vector.size());
        for (float value : vector) {
            normalized.add(value / norm);
        }
        log.info("向量归一化完成，模长: {}", 1.0f);
        return normalized;
    }
    
    /**
     * 检查向量质量，确保具有足够的区分度
     * @param vector 向量
     * @return 是否通过质量检查
     */
    private boolean checkVectorQuality(List<Float> vector) {
        if (vector == null || vector.isEmpty()) {
            log.warn("向量为空，质量检查失败");
            return false;
        }
        
        // 检查向量模长
        float norm = 0.0f;
        for (float value : vector) {
            norm += value * value;
        }
        norm = (float) Math.sqrt(norm);
        
        if (norm == 0) {
            log.warn("向量模长为0，质量检查失败");
            return false;
        }
        
        // 检查向量方差
        float mean = 0.0f;
        for (float value : vector) {
            mean += value;
        }
        mean /= vector.size();
        
        float variance = 0.0f;
        for (float value : vector) {
            variance += (value - mean) * (value - mean);
        }
        variance /= vector.size();
        
        if (variance < 0.001) {
            log.warn("向量方差过小，质量检查失败，方差: {}", variance);
            return false;
        }
        
        log.info("向量质量检查通过，模长: {}, 方差: {}", norm, variance);
        return true;
    }
}
