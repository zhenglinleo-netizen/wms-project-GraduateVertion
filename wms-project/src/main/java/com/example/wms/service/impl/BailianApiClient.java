package com.example.wms.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 千问百炼API客户端
 * 实现文本、图片和多模态向量化功能
 */
@Slf4j
@Component
public class BailianApiClient {

    @Value("${bailian.api.url:https://ark.cn-beijing.volces.com/api/v3/embeddings}")
    private String apiUrl;

    @Value("${bailian.api.key:test_key}")
    private String apiKey;

    private final RestTemplate restTemplate;
    private static final int MAX_RETRIES = 3;
    private static final long RETRY_DELAY_MS = 1000;
    private static final int CONNECTION_TIMEOUT = 10000;
    private static final int READ_TIMEOUT = 15000;

    public BailianApiClient() {
        // 配置RestTemplate超时设置
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(CONNECTION_TIMEOUT);
        factory.setReadTimeout(READ_TIMEOUT);
        this.restTemplate = new RestTemplate(factory);
    }

    /**
     * 文本向量化
     * @param text 文本内容
     * @return 向量
     * @throws Exception 异常
     */
    public List<Float> embedText(String text) throws Exception {
        log.info("千问百炼API：文本向量化，文本长度: {}", text.length());
        int retryCount = 0;
        while (retryCount < MAX_RETRIES) {
            try {
                // 构建请求参数（与多模态格式一致）
                Map<String, Object> requestBody = new HashMap<>();
                requestBody.put("model", "qwen3-vl-embedding");
                
                Map<String, Object> input = new HashMap<>();
                List<Map<String, Object>> contents = new ArrayList<>();
                Map<String, Object> textContent = new HashMap<>();
                textContent.put("text", text);
                contents.add(textContent);
                input.put("contents", contents);
                requestBody.put("input", input);

                // 创建请求头
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("Authorization", "Bearer " + apiKey);

                // 创建请求实体
                HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

                // 调用API
                log.info("调用千问百炼API进行文本向量化，尝试次数: {}/{}", retryCount + 1, MAX_RETRIES);
                log.info("API URL: {}", apiUrl);
                Map<String, Object> response = restTemplate.postForObject(apiUrl, requestEntity, Map.class);

                // 处理响应
                return processResponse(response, "文本");
            } catch (Exception e) {
                log.error("千问百炼API文本向量化失败: {}", e.getMessage(), e);
                retryCount++;
                if (retryCount < MAX_RETRIES) {
                    log.info("等待 {}ms 后重试...", RETRY_DELAY_MS);
                    TimeUnit.MILLISECONDS.sleep(RETRY_DELAY_MS);
                } else {
                    throw e;
                }
            }
        }
        return null;
    }

    /**
     * 图片向量化
     * @param file 图片文件
     * @return 向量
     * @throws Exception 异常
     */
    public List<Float> embedImage(MultipartFile file) throws Exception {
        log.info("千问百炼API：图片向量化，文件大小: {}", file.getSize());
        int retryCount = 0;
        while (retryCount < MAX_RETRIES) {
            try {
                // 将图片转换为Base64
                String imageBase64 = imageToBase64(file);

                // 构建请求参数
                Map<String, Object> requestBody = new HashMap<>();
                requestBody.put("model", "qwen3-vl-embedding");
                
                Map<String, Object> input = new HashMap<>();
                List<Map<String, Object>> contents = new ArrayList<>();
                Map<String, Object> imageContent = new HashMap<>();
                imageContent.put("image", imageBase64);
                contents.add(imageContent);
                input.put("contents", contents);
                requestBody.put("input", input);

                // 创建请求头
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("Authorization", "Bearer " + apiKey);

                // 创建请求实体
                HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

                // 调用API
                log.info("调用千问百炼API进行图片向量化，尝试次数: {}/{}", retryCount + 1, MAX_RETRIES);
                log.info("API URL: {}", apiUrl);
                Map<String, Object> response = restTemplate.postForObject(apiUrl, requestEntity, Map.class);

                // 处理响应
                return processResponse(response, "图片");
            } catch (Exception e) {
                log.error("千问百炼API图片向量化失败: {}", e.getMessage(), e);
                retryCount++;
                if (retryCount < MAX_RETRIES) {
                    log.info("等待 {}ms 后重试...", RETRY_DELAY_MS);
                    TimeUnit.MILLISECONDS.sleep(RETRY_DELAY_MS);
                } else {
                    throw e;
                }
            }
        }
        return null;
    }

    /**
     * 多模态向量化
     * @param text 文本内容
     * @param file 图片文件
     * @return 向量
     * @throws Exception 异常
     */
    public List<Float> embedMultimodal(String text, MultipartFile file) throws Exception {
        log.info("千问百炼API：多模态向量化");
        int retryCount = 0;
        while (retryCount < MAX_RETRIES) {
            try {
                // 将图片转换为Base64
                String imageBase64 = imageToBase64(file);

                // 构建请求参数
                Map<String, Object> requestBody = new HashMap<>();
                requestBody.put("model", "qwen3-vl-embedding");
                
                Map<String, Object> input = new HashMap<>();
                List<Map<String, Object>> contents = new ArrayList<>();
                Map<String, Object> textContent = new HashMap<>();
                textContent.put("text", text);
                contents.add(textContent);
                Map<String, Object> imageContent = new HashMap<>();
                imageContent.put("image", imageBase64);
                contents.add(imageContent);
                input.put("contents", contents);
                requestBody.put("input", input);

                // 创建请求头
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("Authorization", "Bearer " + apiKey);

                // 创建请求实体
                HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

                // 调用API
                log.info("调用千问百炼API进行多模态向量化，尝试次数: {}/{}", retryCount + 1, MAX_RETRIES);
                log.info("API URL: {}", apiUrl);
                Map<String, Object> response = restTemplate.postForObject(apiUrl, requestEntity, Map.class);

                // 处理响应
                return processResponse(response, "多模态");
            } catch (Exception e) {
                log.error("千问百炼API多模态向量化失败: {}", e.getMessage(), e);
                retryCount++;
                if (retryCount < MAX_RETRIES) {
                    log.info("等待 {}ms 后重试...", RETRY_DELAY_MS);
                    TimeUnit.MILLISECONDS.sleep(RETRY_DELAY_MS);
                } else {
                    throw e;
                }
            }
        }
        return null;
    }

    /**
     * 处理API响应
     * @param response API响应
     * @param type 向量化类型
     * @return 向量
     */
    private List<Float> processResponse(Map<String, Object> response, String type) {
        if (response != null) {
            // 尝试OpenAI格式
            if (response.containsKey("data")) {
                List<Map<String, Object>> data = (List<Map<String, Object>>) response.get("data");
                if (!data.isEmpty()) {
                    Map<String, Object> item = data.get(0);
                    if (item.containsKey("embedding")) {
                        List<Double> vectorDouble = (List<Double>) item.get("embedding");
                        List<Float> vectorFloat = new ArrayList<>();
                        for (Double value : vectorDouble) {
                            vectorFloat.add(value.floatValue());
                        }
                        log.info("千问百炼API{}向量化成功，向量维度: {}", type, vectorFloat.size());
                        log.info("向量前10个值: {}", vectorFloat.subList(0, Math.min(10, vectorFloat.size())));
                        return vectorFloat;
                    }
                }
            }
            // 尝试千问百炼原生格式
            else if (response.containsKey("output")) {
                Map<String, Object> output = (Map<String, Object>) response.get("output");
                if (output.containsKey("embeddings")) {
                    List<Map<String, Object>> embeddings = (List<Map<String, Object>>) output.get("embeddings");
                    if (!embeddings.isEmpty()) {
                        Map<String, Object> embedding = embeddings.get(0);
                        if (embedding.containsKey("embedding")) {
                            List<Double> vectorDouble = (List<Double>) embedding.get("embedding");
                            List<Float> vectorFloat = new ArrayList<>();
                            for (Double value : vectorDouble) {
                                vectorFloat.add(value.floatValue());
                            }
                            log.info("千问百炼API{}向量化成功，向量维度: {}", type, vectorFloat.size());
                            log.info("向量前10个值: {}", vectorFloat.subList(0, Math.min(10, vectorFloat.size())));
                            return vectorFloat;
                        }
                    }
                }
            }
        }
        log.warn("千问百炼API返回无效响应: {}", response);
        return null;
    }

    /**
     * 将图片转换为Base64
     * @param file 图片文件
     * @return Base64编码的图片，带有正确的前缀
     * @throws IOException 异常
     */
    private String imageToBase64(MultipartFile file) throws IOException {
        byte[] imageBytes = file.getBytes();
        String base64 = Base64.getEncoder().encodeToString(imageBytes);
        String contentType = file.getContentType();
        if (contentType == null) {
            contentType = "image/jpeg"; // 默认使用jpeg格式
        }
        return "data:" + contentType + ";base64," + base64;
    }
}
