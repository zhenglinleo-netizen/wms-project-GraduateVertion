package com.example.wms.service.impl;

import com.example.wms.service.MilvusService;
import io.milvus.client.MilvusServiceClient;
import io.milvus.common.clientenum.ConsistencyLevelEnum;
import io.milvus.grpc.DataType;
import io.milvus.grpc.SearchResults;
import io.milvus.param.MetricType;
import io.milvus.param.R;
import io.milvus.param.collection.CreateCollectionParam;
import io.milvus.param.collection.FieldType;
import io.milvus.param.collection.HasCollectionParam;
import io.milvus.param.dml.InsertParam;
import io.milvus.param.dml.QueryParam;
import io.milvus.param.dml.SearchParam;
import io.milvus.response.QueryResultsWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class MilvusServiceImpl implements MilvusService {

    @Autowired(required = false)
    private MilvusServiceClient milvusClient;

    @Override
    public SearchResults search(String collectionName, List<List<Float>> vectors, int topK) {
        if (milvusClient == null) {
            log.warn("Milvus client not initialized, cannot perform search");
            throw new RuntimeException("Milvus service not available");
        }
        return search(collectionName, vectors, topK, MetricType.IP);
    }

    @Override
    public SearchResults search(String collectionName, List<List<Float>> vectors, int topK, MetricType metricType) {
        if (milvusClient == null) {
            log.warn("Milvus client not initialized, cannot perform search");
            throw new RuntimeException("Milvus service not available");
        }
        return search(collectionName, vectors, topK, metricType, 32); // 默认nprobe=32，优化搜索性能
    }
    
    /**
     * 带自定义nprobe参数的搜索方法
     */
    public SearchResults search(String collectionName, List<List<Float>> vectors, int topK, MetricType metricType, int nprobe) {
        if (milvusClient == null) {
            log.warn("Milvus client not initialized, cannot perform search");
            throw new RuntimeException("Milvus service not available");
        }
        SearchParam searchParam = SearchParam.newBuilder()
                .withCollectionName(collectionName)
                .withMetricType(metricType)
                .withTopK(topK)
                .withVectors(vectors)
                .withVectorFieldName("embedding")
                .withOutFields(Collections.singletonList("id"))
                .withParams(getOptimizedSearchParams(nprobe))
                .build();

        R<SearchResults> response = milvusClient.search(searchParam);
        if (response.getStatus() != R.Status.Success.getCode()) {
            log.error("Milvus search failed: {}", response.getMessage());
            throw new RuntimeException("Milvus search failed: " + response.getMessage());
        }
        return response.getData();
    }

    @Override
    public List<Float> getVector(String collectionName, Long id) {
        if (milvusClient == null) {
            log.warn("Milvus client not initialized, cannot get vector by id");
            return null;
        }
        QueryParam queryParam = QueryParam.newBuilder()
                .withCollectionName(collectionName)
                .withExpr("id == " + id)
                .withOutFields(Collections.singletonList("embedding"))
                .build();

        R<io.milvus.grpc.QueryResults> response = milvusClient.query(queryParam);
        if (response.getStatus() != R.Status.Success.getCode()) {
            log.error("Milvus query failed: {}", response.getMessage());
            throw new RuntimeException("Milvus query failed: " + response.getMessage());
        }

        QueryResultsWrapper wrapper = new QueryResultsWrapper(response.getData());
        List<QueryResultsWrapper.RowRecord> records = wrapper.getRowRecords();
        if (records.isEmpty()) {
            return null;
        }
        return (List<Float>) records.get(0).get("embedding");
    }

    @Override
    public boolean hasVector(String collectionName, Long id) {
        if (milvusClient == null) {
            log.warn("Milvus client not initialized, cannot check vector existence");
            return false;
        }
        QueryParam queryParam = QueryParam.newBuilder()
                .withCollectionName(collectionName)
                .withExpr("id == " + id)
                .withOutFields(Collections.singletonList("id"))
                .build();

        R<io.milvus.grpc.QueryResults> response = milvusClient.query(queryParam);
        if (response.getStatus() != R.Status.Success.getCode()) {
            log.error("Milvus query failed: {}", response.getMessage());
            return false;
        }

        QueryResultsWrapper wrapper = new QueryResultsWrapper(response.getData());
        List<QueryResultsWrapper.RowRecord> records = wrapper.getRowRecords();
        return !records.isEmpty();
    }

    @Override
    public void insert(String collectionName, String partitionName, List<List<Float>> vectors, List<Long> ids) {
        if (milvusClient == null) {
            log.error("Milvus client not initialized, cannot insert vectors");
            throw new RuntimeException("Milvus service not available");
        }
        
        // 根据集合名称确定期望的向量维度
        int expectedDimension = getExpectedDimension(collectionName);
        
        // 验证向量维度
        for (List<Float> vec : vectors) {
            if (vec.size() != expectedDimension) {
                throw new RuntimeException("Vector dimension mismatch: expected " + expectedDimension + ", got " + vec.size());
            }
        }
        
        // 自动创建collection（如果不存在）
        boolean collectionExists = false;
        try {
            collectionExists = this.collectionExists(collectionName);
        } catch (Exception e) {
            log.warn("Error checking collection existence: {}. Assuming collection exists.", e.getMessage());
            collectionExists = true; // 假设集合存在，避免创建操作
        }
        
        if (!collectionExists) {
            try {
                log.info("Collection {} does not exist, creating it...", collectionName);
                createCollection(collectionName, expectedDimension, MetricType.IP);
            } catch (Exception e) {
                log.warn("Error creating collection: {}. Continuing with insert.", e.getMessage());
                // 继续执行插入操作，可能集合已经存在
            }
        }

        List<InsertParam.Field> fields = new ArrayList<>();
        fields.add(new InsertParam.Field("id", ids));
        fields.add(new InsertParam.Field("embedding", vectors));

        InsertParam.Builder builder = InsertParam.newBuilder()
                .withCollectionName(collectionName)
                .withFields(fields);
        
        if (partitionName != null && !partitionName.isEmpty()) {
            builder.withPartitionName(partitionName);
        }

        try {
            R<io.milvus.grpc.MutationResult> response = milvusClient.insert(builder.build());
            if (response.getStatus() != R.Status.Success.getCode()) {
                log.error("Milvus insert failed: {}", response.getMessage());
                throw new RuntimeException("Milvus insert failed: " + response.getMessage());
            }
            
            log.info("Successfully inserted {} vectors into collection {}", ids.size(), collectionName);
        } catch (Exception e) {
            log.error("Error inserting vectors: {}", e.getMessage());
            throw new RuntimeException("Error inserting vectors: " + e.getMessage());
        }
        
        // 重新加载集合到内存，确保数据在管理界面中可见
        try {
            loadCollection(collectionName);
        } catch (Exception e) {
            log.warn("Error loading collection: {}. Data may not be immediately visible in management interface.", e.getMessage());
            // 不抛出异常，确保插入操作能够完成
        }
    }

    @Override
    public void insertMultiDimension(String collectionName, String partitionName, List<List<Float>> styleVectors, List<List<Float>> typeVectors, List<List<Float>> imageVectors, List<Long> ids) {
        if (milvusClient == null) {
            log.error("Milvus client not initialized, cannot insert vectors");
            throw new RuntimeException("Milvus service not available");
        }
        
        // 验证向量维度
        int expectedDimension = 1024; // 多维度向量维度
        for (List<Float> vec : styleVectors) {
            if (vec.size() != expectedDimension) {
                throw new RuntimeException("Style vector dimension mismatch: expected " + expectedDimension + ", got " + vec.size());
            }
        }
        for (List<Float> vec : typeVectors) {
            if (vec.size() != expectedDimension) {
                throw new RuntimeException("Type vector dimension mismatch: expected " + expectedDimension + ", got " + vec.size());
            }
        }
        for (List<Float> vec : imageVectors) {
            if (vec.size() != expectedDimension) {
                throw new RuntimeException("Image vector dimension mismatch: expected " + expectedDimension + ", got " + vec.size());
            }
        }
        
        // 自动创建collection（如果不存在）
        if (!collectionExists(collectionName)) {
            log.info("Multi-dimension collection {} does not exist, creating it...", collectionName);
            createMultiDimensionCollection(collectionName, expectedDimension, MetricType.IP);
        }

        List<InsertParam.Field> fields = new ArrayList<>();
        fields.add(new InsertParam.Field("id", ids));
        fields.add(new InsertParam.Field("style_embedding", styleVectors));
        fields.add(new InsertParam.Field("type_embedding", typeVectors));
        fields.add(new InsertParam.Field("image_embedding", imageVectors));

        InsertParam.Builder builder = InsertParam.newBuilder()
                .withCollectionName(collectionName)
                .withFields(fields);
        
        if (partitionName != null && !partitionName.isEmpty()) {
            builder.withPartitionName(partitionName);
        }

        R<io.milvus.grpc.MutationResult> response = milvusClient.insert(builder.build());
        if (response.getStatus() != R.Status.Success.getCode()) {
            log.error("Milvus multi-dimension insert failed: {}", response.getMessage());
            throw new RuntimeException("Milvus multi-dimension insert failed: " + response.getMessage());
        }
        
        log.info("Successfully inserted {} multi-dimension vectors into collection {}", ids.size(), collectionName);
        
        // 重新加载集合到内存，确保数据在管理界面中可见
        loadCollection(collectionName);
    }

    @Override
    public void createCollection(String collectionName, int dimension, MetricType metricType) {
        if (milvusClient == null) {
            log.warn("Milvus client not initialized, cannot create collection");
            throw new RuntimeException("Milvus service not available");
        }
        try {
            log.info("开始创建Milvus集合...");
            log.info("集合名称: {}", collectionName);
            log.info("向量维度: {}", dimension);
            log.info("度量类型: {}", metricType);
            
            // 定义id字段
            log.info("定义ID字段...");
            FieldType idField = FieldType.newBuilder()
                    .withName("id")
                    .withDataType(DataType.Int64)
                    .withPrimaryKey(true)
                    .withAutoID(false)
                    .build();
            log.info("ID字段定义完成");

            // 定义向量字段
            log.info("定义向量字段...");
            FieldType vectorField = FieldType.newBuilder()
                    .withName("embedding")
                    .withDataType(DataType.FloatVector)
                    .withDimension(dimension)
                    .build();
            log.info("向量字段定义完成");

            // 创建collection参数
            log.info("构建创建集合参数...");
            CreateCollectionParam createCollectionParam = CreateCollectionParam.newBuilder()
                    .withCollectionName(collectionName)
                    .withDescription("Material vectors collection")
                    .withShardsNum(2)
                    .addFieldType(idField)
                    .addFieldType(vectorField)
                    .withConsistencyLevel(ConsistencyLevelEnum.EVENTUALLY)
                    .build();
            log.info("创建集合参数构建完成");

            log.info("调用Milvus客户端创建集合...");
            R<io.milvus.param.RpcStatus> response = milvusClient.createCollection(createCollectionParam);
            log.info("Milvus创建集合响应状态: {}", response.getStatus());
            log.info("Milvus创建集合响应消息: {}", response.getMessage());
            
            if (response.getStatus() != R.Status.Success.getCode()) {
                log.error("创建集合失败 {}: {}", collectionName, response.getMessage());
                throw new RuntimeException("Failed to create collection: " + response.getMessage());
            }

            log.info("成功创建集合 {}，维度: {}", collectionName, dimension);
            
            // 创建索引以优化搜索性能
            log.info("开始创建索引...");
            createIndex(collectionName, metricType);
            log.info("索引创建完成");
        } catch (io.milvus.exception.MilvusException e) {
            log.error("Milvus异常创建集合 {}: {}", 
                    collectionName, e.getMessage(), e);
            throw new RuntimeException("Milvus error creating collection: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("创建集合时异常 {}: {}", collectionName, e.getMessage(), e);
            throw new RuntimeException("Error creating collection: " + e.getMessage(), e);
        }
    }

    @Override
    public void createMultiDimensionCollection(String collectionName, int dimension, MetricType metricType) {
        if (milvusClient == null) {
            log.warn("Milvus client not initialized, cannot create collection");
            throw new RuntimeException("Milvus service not available");
        }
        try {
            log.info("开始创建多维度Milvus集合...");
            log.info("集合名称: {}", collectionName);
            log.info("向量维度: {}", dimension);
            log.info("度量类型: {}", metricType);
            
            // 定义id字段
            log.info("定义ID字段...");
            FieldType idField = FieldType.newBuilder()
                    .withName("id")
                    .withDataType(DataType.Int64)
                    .withPrimaryKey(true)
                    .withAutoID(false)
                    .build();
            log.info("ID字段定义完成");

            // 定义风格向量字段
            log.info("定义风格向量字段...");
            FieldType styleVectorField = FieldType.newBuilder()
                    .withName("style_embedding")
                    .withDataType(DataType.FloatVector)
                    .withDimension(dimension)
                    .build();
            log.info("风格向量字段定义完成");

            // 定义类型向量字段
            log.info("定义类型向量字段...");
            FieldType typeVectorField = FieldType.newBuilder()
                    .withName("type_embedding")
                    .withDataType(DataType.FloatVector)
                    .withDimension(dimension)
                    .build();
            log.info("类型向量字段定义完成");

            // 定义图片向量字段
            log.info("定义图片向量字段...");
            FieldType imageVectorField = FieldType.newBuilder()
                    .withName("image_embedding")
                    .withDataType(DataType.FloatVector)
                    .withDimension(dimension)
                    .build();
            log.info("图片向量字段定义完成");

            // 创建collection参数
            log.info("构建创建集合参数...");
            CreateCollectionParam createCollectionParam = CreateCollectionParam.newBuilder()
                    .withCollectionName(collectionName)
                    .withDescription("Multi-dimensional material vectors collection")
                    .withShardsNum(2)
                    .addFieldType(idField)
                    .addFieldType(styleVectorField)
                    .addFieldType(typeVectorField)
                    .addFieldType(imageVectorField)
                    .withConsistencyLevel(ConsistencyLevelEnum.EVENTUALLY)
                    .build();
            log.info("创建集合参数构建完成");

            log.info("调用Milvus客户端创建集合...");
            R<io.milvus.param.RpcStatus> response = milvusClient.createCollection(createCollectionParam);
            log.info("Milvus创建集合响应状态: {}", response.getStatus());
            log.info("Milvus创建集合响应消息: {}", response.getMessage());
            
            if (response.getStatus() != R.Status.Success.getCode()) {
                log.error("创建多维度集合失败 {}: {}", collectionName, response.getMessage());
                throw new RuntimeException("Failed to create multi-dimension collection: " + response.getMessage());
            }

            log.info("成功创建多维度集合 {}，维度: {}", collectionName, dimension);
            
            // 为每个向量字段创建索引以优化搜索性能
            log.info("开始创建风格向量索引...");
            createIndex(collectionName, "style_embedding", metricType);
            log.info("风格向量索引创建完成");
            
            log.info("开始创建类型向量索引...");
            createIndex(collectionName, "type_embedding", metricType);
            log.info("类型向量索引创建完成");
            
            log.info("开始创建图片向量索引...");
            createIndex(collectionName, "image_embedding", metricType);
            log.info("图片向量索引创建完成");
        } catch (io.milvus.exception.MilvusException e) {
            log.error("Milvus异常创建多维度集合 {}: {}", 
                    collectionName, e.getMessage(), e);
            throw new RuntimeException("Milvus error creating multi-dimension collection: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("创建多维度集合时异常 {}: {}", collectionName, e.getMessage(), e);
            throw new RuntimeException("Error creating multi-dimension collection: " + e.getMessage(), e);
        }
    }
    
    /**
     * 创建索引以优化搜索性能
     */
    public void createIndex(String collectionName, MetricType metricType) {
        createIndex(collectionName, "embedding", metricType);
    }
    
    /**
     * 创建指定向量字段的索引以优化搜索性能
     */
    public void createIndex(String collectionName, String fieldName, MetricType metricType) {
        if (milvusClient == null) {
            log.warn("Milvus client not initialized, cannot create index");
            return;
        }
        try {
            // 索引参数配置 - 优化版
            // 对于IVF_FLAT索引，nlist通常设置为 sqrt(数据量)，这里设置为256以适应更大的数据量
            // 对于小数据集，nlist可以设置小一些；对于大数据集，nlist需要设置大一些
            io.milvus.param.index.CreateIndexParam createIndexParam = io.milvus.param.index.CreateIndexParam.newBuilder()
                    .withCollectionName(collectionName)
                    .withFieldName(fieldName)
                    .withIndexType(io.milvus.param.IndexType.IVF_FLAT)
                    .withMetricType(metricType)
                    .withExtraParam("{\"nlist\": 256}")
                    .build();
            
            R<io.milvus.param.RpcStatus> response = milvusClient.createIndex(createIndexParam);
            if (response.getStatus() != R.Status.Success.getCode()) {
                log.error("Failed to create index for field {} in collection {}: {}", fieldName, collectionName, response.getMessage());
                throw new RuntimeException("Failed to create index: " + response.getMessage());
            }
            
            log.info("Successfully created IVF_FLAT index with nlist=256 for field {} in collection {}", fieldName, collectionName);
            
            // 暂时注释掉加载集合到内存的操作，以避免Protobuf版本冲突
            // loadCollection(collectionName);
        } catch (Exception e) {
            log.error("Error creating index for field {} in collection {}: {}", fieldName, collectionName, e.getMessage(), e);
            // 索引创建失败不影响集合使用，只记录错误
        }
    }
    
    /**
     * 加载集合到内存
     */
    public void loadCollection(String collectionName) {
        if (milvusClient == null) {
            log.warn("Milvus client not initialized, cannot load collection");
            return;
        }
        
        // 尝试多次加载，确保加载成功
        int maxAttempts = 3;
        int attempt = 0;
        boolean loaded = false;
        
        while (attempt < maxAttempts && !loaded) {
            attempt++;
            try {
                io.milvus.param.collection.LoadCollectionParam loadParam = io.milvus.param.collection.LoadCollectionParam.newBuilder()
                        .withCollectionName(collectionName)
                        .build();
                
                R<io.milvus.param.RpcStatus> response = milvusClient.loadCollection(loadParam);
                if (response.getStatus() == R.Status.Success.getCode()) {
                    log.info("Successfully loaded collection {} into memory (attempt {}/{})", collectionName, attempt, maxAttempts);
                    loaded = true;
                } else {
                    log.warn("Failed to load collection {} (attempt {}/{}): {}", collectionName, attempt, maxAttempts, response.getMessage());
                    // 等待一段时间后重试
                    Thread.sleep(1000);
                }
            } catch (Exception e) {
                log.warn("Error loading collection {} (attempt {}/{}): {}", collectionName, attempt, maxAttempts, e.getMessage());
                // 等待一段时间后重试
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        
        if (!loaded) {
            log.error("Failed to load collection {} after {} attempts", collectionName, maxAttempts);
        }
    }
    
    /**
     * 根据集合名称获取期望的向量维度
     */
    private int getExpectedDimension(String collectionName) {
        if ("materials_text".equals(collectionName)) {
            return 1024; // 与向量生成服务维度一致
        } else if ("materials_multi".equals(collectionName)) {
            return 1024; // 适配Milvus集合的1024维配置
        } else {
            return 1024; // 默认使用1024维度（与向量生成服务一致）
        }
    }

    /**
     * 优化搜索参数
     */
    public String getOptimizedSearchParams(int nprobe) {
        return String.format("{\"nprobe\": %d}", nprobe);
    }

    @Override
    public boolean collectionExists(String collectionName) {
        if (milvusClient == null) {
            log.warn("Milvus client not initialized, cannot check collection existence");
            return false;
        }
        try {
            HasCollectionParam hasCollectionParam = HasCollectionParam.newBuilder()
                    .withCollectionName(collectionName)
                    .build();

            R<Boolean> response = milvusClient.hasCollection(hasCollectionParam);
            if (response.getStatus() != R.Status.Success.getCode()) {
                log.warn("Failed to check collection existence: {}. Collection may not exist or Milvus is not connected.", 
                        response.getMessage());
                return false;
            }

            boolean exists = response.getData();
            log.debug("Collection {} exists: {}", collectionName, exists);
            return exists;
        } catch (java.lang.IllegalAccessError e) {
            // 处理Protobuf版本冲突错误
            log.warn("Protobuf version conflict error when checking collection existence: {}. Assuming collection exists.", e.getMessage());
            return true; // 假设集合存在，避免进一步的Protobuf操作
        } catch (Exception e) {
            log.warn("Error checking collection existence: {}. Milvus may not be available.", e.getMessage());
            return false;
        }
    }

    @Override
    public Map<Long, Float> getSimilarMaterials(String collectionName, List<Float> vector, int topK) {
        return getSimilarMaterials(collectionName, vector, topK, 128); // 进一步增加nprobe值以提高搜索准确性
    }
    
    /**
     * 带自定义nprobe参数的相似辅料搜索方法
     */
    public Map<Long, Float> getSimilarMaterials(String collectionName, List<Float> vector, int topK, int nprobe) {
        Map<Long, Float> materialScores = new HashMap<>();

        if (milvusClient == null) {
            log.error("Milvus client not initialized, cannot perform search");
            return materialScores;
        }

        try {
            // 验证向量
            if (vector == null || vector.isEmpty()) {
                log.error("Vector cannot be empty");
                return materialScores;
            }
            
            // 验证向量维度
            int expectedDimension = getExpectedDimension(collectionName);
            if (vector.size() != expectedDimension) {
                log.error("Vector dimension must be {}, got {}", expectedDimension, vector.size());
                return materialScores;
            }

            // 检查collection是否存在
            if (!collectionExists(collectionName)) {
                log.warn("Collection {} does not exist, returning empty results", collectionName);
                return materialScores;
            }

            // 确保集合已加载到内存
            loadCollection(collectionName);

            // 构建搜索参数
            List<List<Float>> vectors = Collections.singletonList(vector);
            SearchParam searchParam = SearchParam.newBuilder()
                    .withCollectionName(collectionName)
                    .withMetricType(MetricType.IP)
                    .withTopK(topK)
                    .withVectors(vectors)
                    .withVectorFieldName("embedding")
                    .withOutFields(Collections.singletonList("id"))
                    .withParams(getOptimizedSearchParams(nprobe))
                    .build();

            log.info("Performing Milvus search on collection {} with topK={}, nprobe={}", collectionName, topK, nprobe);
            R<SearchResults> response = milvusClient.search(searchParam);
            if (response.getStatus() != R.Status.Success.getCode()) {
                log.error("Milvus search failed: {}", response.getMessage());
                return materialScores;
            }

            // 解析搜索结果 - 使用SearchResults直接获取数据
            SearchResults searchResults = response.getData();
            if (searchResults != null) {
                // 获取搜索结果
                io.milvus.grpc.SearchResultData results = searchResults.getResults();
                
                if (results != null) {
                    // 获取ID和分数
                    io.milvus.grpc.IDs ids = results.getIds();
                    if (ids != null && ids.hasIntId()) {
                        List<Long> idList = ids.getIntId().getDataList();
                        List<Float> scores = results.getScoresList();
                        
                        int resultSize = Math.min(idList.size(), scores.size());
                        for (int i = 0; i < resultSize; i++) {
                            long materialId = idList.get(i);
                            float similarity = scores.get(i);
                            materialScores.put(materialId, similarity);
                            log.debug("Found similar material: ID={}, Score={}", materialId, similarity);
                        }
                    } else {
                        log.warn("No valid IDs found in search results");
                    }
                } else {
                    log.warn("No search results data returned");
                }
            } else {
                log.warn("No search results returned from Milvus");
            }

            log.info("Found {} similar materials in collection {} with nprobe={}", materialScores.size(), collectionName, nprobe);
        } catch (Exception e) {
            log.error("Error searching similar materials: {}", e.getMessage(), e);
        }

        return materialScores;
    }

    @Override
    public Map<Long, Float> getSimilarMaterialsByStyle(String collectionName, List<Float> styleVector, int topK) {
        return getSimilarMaterialsByField(collectionName, styleVector, topK, 64, "style_embedding");
    }

    @Override
    public Map<Long, Float> getSimilarMaterialsByType(String collectionName, List<Float> typeVector, int topK) {
        return getSimilarMaterialsByField(collectionName, typeVector, topK, 64, "type_embedding");
    }

    @Override
    public Map<Long, Float> getSimilarMaterialsByImage(String collectionName, List<Float> imageVector, int topK) {
        return getSimilarMaterialsByField(collectionName, imageVector, topK, 64, "image_embedding");
    }

    /**
     * 基于指定向量字段的相似辅料搜索方法
     */
    private Map<Long, Float> getSimilarMaterialsByField(String collectionName, List<Float> vector, int topK, int nprobe, String fieldName) {
        Map<Long, Float> materialScores = new HashMap<>();

        if (milvusClient == null) {
            log.error("Milvus client not initialized, cannot perform search");
            return materialScores;
        }

        try {
            // 验证向量
            if (vector == null || vector.isEmpty()) {
                log.error("Vector cannot be empty");
                return materialScores;
            }
            
            // 验证向量维度
            int expectedDimension = 1024; // 多维度向量维度
            if (vector.size() != expectedDimension) {
                log.error("Vector dimension must be {}, got {}", expectedDimension, vector.size());
                return materialScores;
            }

            // 检查collection是否存在
            if (!collectionExists(collectionName)) {
                log.warn("Collection {} does not exist, returning empty results", collectionName);
                return materialScores;
            }

            // 构建搜索参数
            List<List<Float>> vectors = Collections.singletonList(vector);
            SearchParam searchParam = SearchParam.newBuilder()
                    .withCollectionName(collectionName)
                    .withMetricType(MetricType.IP)
                    .withTopK(topK)
                    .withVectors(vectors)
                    .withVectorFieldName(fieldName)
                    .withOutFields(Collections.singletonList("id"))
                    .withParams(getOptimizedSearchParams(nprobe))
                    .build();

            R<SearchResults> response = milvusClient.search(searchParam);
            if (response.getStatus() != R.Status.Success.getCode()) {
                log.error("Milvus search failed: {}", response.getMessage());
                return materialScores;
            }

            // 解析搜索结果 - 使用SearchResults直接获取数据
            SearchResults searchResults = response.getData();
            if (searchResults != null) {
                // 获取搜索结果
                io.milvus.grpc.SearchResultData results = searchResults.getResults();
                
                if (results != null) {
                    // 获取ID和分数
                    io.milvus.grpc.IDs ids = results.getIds();
                    if (ids != null && ids.hasIntId()) {
                        List<Long> idList = ids.getIntId().getDataList();
                        List<Float> scores = results.getScoresList();
                        
                        int resultSize = Math.min(idList.size(), scores.size());
                        for (int i = 0; i < resultSize; i++) {
                            long materialId = idList.get(i);
                            float similarity = scores.get(i);
                            materialScores.put(materialId, similarity);
                            log.debug("Found similar material by {}: ID={}, Score={}", fieldName, materialId, similarity);
                        }
                    }
                }
            }

            log.info("Found {} similar materials in collection {} by {} with nprobe={}", materialScores.size(), collectionName, fieldName, nprobe);
        } catch (Exception e) {
            log.error("Error searching similar materials by {}: {}", fieldName, e.getMessage(), e);
        }

        return materialScores;
    }

    @Override
    public void deleteById(String collectionName, Long id) {
        if (milvusClient == null) {
            log.warn("Milvus client not initialized, cannot delete vector");
            return;
        }
        try {
            // 检查collection是否存在
            if (!collectionExists(collectionName)) {
                log.warn("Collection {} does not exist, skipping delete operation", collectionName);
                return;
            }

            // 构建删除参数
            io.milvus.param.dml.DeleteParam deleteParam = io.milvus.param.dml.DeleteParam.newBuilder()
                    .withCollectionName(collectionName)
                    .withExpr("id == " + id)
                    .build();

            // 执行删除操作
            R<io.milvus.grpc.MutationResult> response = milvusClient.delete(deleteParam);
            if (response.getStatus() != R.Status.Success.getCode()) {
                log.error("Milvus delete failed: {}", response.getMessage());
                throw new RuntimeException("Milvus delete failed: " + response.getMessage());
            }

            log.info("Successfully deleted vector with ID {} from collection {}", id, collectionName);
        } catch (Exception e) {
            log.error("Error deleting vector with ID {} from collection {}: {}", id, collectionName, e.getMessage(), e);
            // 抛出异常，让调用方处理
            throw new RuntimeException("Error deleting vector: " + e.getMessage(), e);
        }
    }
}
