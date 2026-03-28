package com.example.wms.service;

import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;

/**
 * 文本和图片向量化服务接口
 * 基于简单的特征编码实现，不依赖外部API
 */
public interface TextImageEmbeddingService {

    /**
     * 基于辅料信息进行向量化
     * @param materialInfo 辅料信息（包含名称、颜色、具体类型、风格等）
     * @param imageFile 辅料图片
     * @return 向量表示（Float列表）
     * @throws Exception 向量化异常
     */
    List<Float> embedMaterial(Map<String, Object> materialInfo, MultipartFile imageFile) throws Exception;

    /**
     * 文本向量化
     * @param text 文本内容
     * @return 向量表示（Float列表）
     * @throws Exception 向量化异常
     */
    List<Float> embedText(String text) throws Exception;

    /**
     * 图片向量化
     * @param file 图片文件
     * @return 向量表示（Float列表）
     * @throws Exception 向量化异常
     */
    List<Float> embedImage(MultipartFile file) throws Exception;

    /**
     * 获取向量维度
     * @return 向量维度
     */
    int getVectorDimension();
}
