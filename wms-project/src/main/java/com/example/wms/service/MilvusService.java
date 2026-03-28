package com.example.wms.service;

import io.milvus.grpc.SearchResults;
import io.milvus.param.MetricType;

import java.util.List;
import java.util.Map;

public interface MilvusService {
    
    /**
     * Search for similar vectors in Milvus
     * @param collectionName The name of the collection
     * @param vectors The target vectors to search for
     * @param topK Number of nearest neighbors to return
     * @return SearchResults
     */
    SearchResults search(String collectionName, List<List<Float>> vectors, int topK);

    /**
     * Search for similar vectors with specified metric type
     * @param collectionName The name of the collection
     * @param vectors The target vectors to search for
     * @param topK Number of nearest neighbors to return
     * @param metricType Metric type for similarity calculation
     * @return SearchResults
     */
    SearchResults search(String collectionName, List<List<Float>> vectors, int topK, MetricType metricType);

    List<Float> getVector(String collectionName, Long id);
    
    /**
     * Check if a vector exists for the given ID
     * @param collectionName The name of the collection
     * @param id The ID to check
     * @return True if vector exists, false otherwise
     */
    boolean hasVector(String collectionName, Long id);
    
    /**
     * Insert vectors into Milvus
     * @param collectionName The name of the collection
     * @param partitionName The name of the partition (optional)
     * @param vectors The vectors to insert
     * @param ids The corresponding IDs
     */
    void insert(String collectionName, String partitionName, List<List<Float>> vectors, List<Long> ids);
    
    /**
     * Insert multi-dimensional vectors into Milvus
     * @param collectionName The name of the collection
     * @param partitionName The name of the partition (optional)
     * @param styleVectors Style vectors to insert
     * @param typeVectors Type vectors to insert
     * @param imageVectors Image vectors to insert
     * @param ids The corresponding IDs
     */
    void insertMultiDimension(String collectionName, String partitionName, List<List<Float>> styleVectors, List<List<Float>> typeVectors, List<List<Float>> imageVectors, List<Long> ids);

    /**
     * Create Milvus collection for materials
     * @param collectionName The name of the collection
     * @param dimension Vector dimension
     * @param metricType Metric type for similarity calculation
     */
    void createCollection(String collectionName, int dimension, MetricType metricType);
    
    /**
     * Create Milvus collection with multiple vector fields for multi-dimensional search
     * @param collectionName The name of the collection
     * @param dimension Vector dimension
     * @param metricType Metric type for similarity calculation
     */
    void createMultiDimensionCollection(String collectionName, int dimension, MetricType metricType);

    /**
     * Check if collection exists
     * @param collectionName The name of the collection
     * @return True if collection exists, false otherwise
     */
    boolean collectionExists(String collectionName);

    /**
     * Get similar materials with their scores
     * @param collectionName The name of the collection
     * @param vector The target vector
     * @param topK Number of nearest neighbors to return
     * @return Map of material IDs to similarity scores
     */
    Map<Long, Float> getSimilarMaterials(String collectionName, List<Float> vector, int topK);
    
    /**
     * Get similar materials by style
     * @param collectionName The name of the collection
     * @param styleVector The style vector
     * @param topK Number of nearest neighbors to return
     * @return Map of material IDs to similarity scores
     */
    Map<Long, Float> getSimilarMaterialsByStyle(String collectionName, List<Float> styleVector, int topK);
    
    /**
     * Get similar materials by type
     * @param collectionName The name of the collection
     * @param typeVector The type vector
     * @param topK Number of nearest neighbors to return
     * @return Map of material IDs to similarity scores
     */
    Map<Long, Float> getSimilarMaterialsByType(String collectionName, List<Float> typeVector, int topK);
    
    /**
     * Get similar materials by image
     * @param collectionName The name of the collection
     * @param imageVector The image vector
     * @param topK Number of nearest neighbors to return
     * @return Map of material IDs to similarity scores
     */
    Map<Long, Float> getSimilarMaterialsByImage(String collectionName, List<Float> imageVector, int topK);

    /**
     * Delete vector by ID
     * @param collectionName The name of the collection
     * @param id The ID of the vector to delete
     */
    void deleteById(String collectionName, Long id);
    
    /**
     * Create index for a collection
     * @param collectionName The name of the collection
     * @param metricType Metric type for similarity calculation
     */
    void createIndex(String collectionName, MetricType metricType);
    
    /**
     * Create index for a specific field in a collection
     * @param collectionName The name of the collection
     * @param fieldName The name of the vector field
     * @param metricType Metric type for similarity calculation
     */
    void createIndex(String collectionName, String fieldName, MetricType metricType);
}
