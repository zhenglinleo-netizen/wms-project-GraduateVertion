import sys
import numpy as np
from pymilvus import (
    connections,
    FieldSchema, CollectionSchema, DataType,
    Collection, utility
)

# Configuration
MILVUS_HOST = 'localhost'
MILVUS_PORT = '19530'
TEST_COLLECTION_NAME = 'test_material_embedding'

# Test different vector dimensions to check compatibility
test_dimensions = [384, 768, 1024, 2048]

# Test batch sizes
test_batch_sizes = [1, 10, 100]

def connect_milvus():
    try:
        connections.connect("default", host=MILVUS_HOST, port=MILVUS_PORT)
        print("✓ Connected to Milvus")
        return True
    except Exception as e:
        print(f"✗ Error connecting to Milvus: {e}")
        return False

def create_collection(dimension):
    # Drop existing test collection if it exists
    if utility.has_collection(TEST_COLLECTION_NAME):
        print(f"Dropping existing test collection {TEST_COLLECTION_NAME}...")
        utility.drop_collection(TEST_COLLECTION_NAME)
    
    # Create new collection with specified dimension
    fields = [
        FieldSchema(name="id", dtype=DataType.INT64, is_primary=True, auto_id=False),
        FieldSchema(name="embedding", dtype=DataType.FLOAT_VECTOR, dim=dimension)
    ]
    schema = CollectionSchema(fields, f"Test material embeddings with dimension {dimension}")
    
    try:
        collection = Collection(TEST_COLLECTION_NAME, schema)
        print(f"✓ Created collection with dimension {dimension}")
        return collection
    except Exception as e:
        print(f"✗ Error creating collection: {e}")
        return None

def create_index(collection, metric_type="IP"):
    try:
        # Test different index types
        index_params = {
            "metric_type": metric_type,
            "index_type": "IVF_FLAT",
            "params": {"nlist": 128}
        }
        collection.create_index(field_name="embedding", index_params=index_params)
        print(f"✓ Created IVF_FLAT index with metric_type={metric_type}")
        
        # Load collection into memory
        collection.load()
        print("✓ Collection loaded into memory")
        return True
    except Exception as e:
        print(f"✗ Error creating index: {e}")
        return False

def test_vector_insertion(collection, dimension, batch_size):
    print(f"\nTesting vector insertion with batch size {batch_size}...")
    
    try:
        # Generate random vectors
        batch_ids = list(range(1, batch_size + 1))
        batch_vectors = [np.random.rand(dimension).tolist() for _ in range(batch_size)]
        
        # Insert vectors
        result = collection.insert([batch_ids, batch_vectors])
        print(f"✓ Inserted {batch_size} vectors successfully")
        print(f"  Insertion status: {result.status}")
        print(f"  Inserted entities: {result.insert_count}")
        
        return True
    except Exception as e:
        print(f"✗ Error inserting vectors: {e}")
        return False

def test_vector_search(collection, dimension, top_k=5):
    print("\nTesting vector search...")
    
    try:
        # Generate a random query vector
        query_vector = np.random.rand(dimension).tolist()
        
        # Search parameters
        search_params = {
            "metric_type": "IP",
            "params": {"nprobe": 10}
        }
        
        # Perform search
        results = collection.search(
            data=[query_vector],
            anns_field="embedding",
            param=search_params,
            limit=top_k,
            output_fields=["id"]
        )
        
        print(f"✓ Search completed successfully")
        print(f"  Found {len(results[0])} results")
        
        # Print search results
        for i, result in enumerate(results[0]):
            print(f"  {i+1}. ID: {result.id}, Distance: {result.distance}")
        
        return True
    except Exception as e:
        print(f"✗ Error searching vectors: {e}")
        return False

def test_dimension_validation(collection, wrong_dimension):
    print(f"\nTesting dimension validation with wrong dimension {wrong_dimension}...")
    
    try:
        # Try to insert vector with wrong dimension
        wrong_vector = np.random.rand(wrong_dimension).tolist()
        result = collection.insert([[9999], [wrong_vector]])
        print("✗ Expected dimension validation error, but insertion succeeded (unexpected)")
        return False
    except Exception as e:
        print(f"✓ Dimension validation error caught as expected: {e}")
        return True

def test_error_handling():
    print("\nTesting error handling...")
    
    # Test 1: Non-existent collection
    try:
        non_existent_col = Collection("non_existent_collection")
        print("✗ Expected error for non-existent collection, but no error thrown")
    except Exception as e:
        print(f"✓ Error for non-existent collection caught: {e}")
    
    # Test 2: Invalid vector data
    try:
        # Create a temporary collection
        temp_col = create_collection(384)
        if temp_col:
            # Try to insert invalid vector (not a list of floats)
            temp_col.insert([[1], [["not", "a", "vector"]]])
            print("✗ Expected error for invalid vector data, but no error thrown")
            utility.drop_collection(temp_col.name)
    except Exception as e:
        print(f"✓ Error for invalid vector data caught: {e}")
        if 'temp_col' in locals():
            utility.drop_collection(temp_col.name)

def test_index_optimization(collection, dimension):
    print("\nTesting index optimization...")
    
    # Test different nprobe values
    nprobe_values = [5, 10, 20, 50]
    query_vector = np.random.rand(dimension).tolist()
    
    for nprobe in nprobe_values:
        try:
            search_params = {
                "metric_type": "IP",
                "params": {"nprobe": nprobe}
            }
            
            # Measure search time
            import time
            start_time = time.time()
            results = collection.search(
                data=[query_vector],
                anns_field="embedding",
                param=search_params,
                limit=10,
                output_fields=["id"]
            )
            end_time = time.time()
            
            search_time = (end_time - start_time) * 1000  # Convert to milliseconds
            print(f"  nprobe={nprobe}: {len(results[0])} results in {search_time:.2f} ms")
        except Exception as e:
            print(f"  nprobe={nprobe}: Error - {e}")

def main():
    print("=== Testing Milvus Vector Storage ===")
    
    # 1. Connect to Milvus
    if not connect_milvus():
        print("Exiting due to connection failure")
        sys.exit(1)
    
    # 2. Test with different dimensions
    for dimension in test_dimensions:
        print(f"\n=== Testing with dimension {dimension} ===")
        
        # Create collection
        collection = create_collection(dimension)
        if not collection:
            continue
        
        # Create index
        if not create_index(collection):
            utility.drop_collection(TEST_COLLECTION_NAME)
            continue
        
        # Test insertion with different batch sizes
        for batch_size in test_batch_sizes:
            test_vector_insertion(collection, dimension, batch_size)
        
        # Test search
        test_vector_search(collection, dimension)
        
        # Test dimension validation
        test_dimension_validation(collection, dimension + 100)  # Wrong dimension
        
        # Test index optimization
        test_index_optimization(collection, dimension)
        
        # Clean up
        utility.drop_collection(TEST_COLLECTION_NAME)
        print(f"✓ Cleaned up collection with dimension {dimension}")
    
    # 3. Test error handling
    test_error_handling()
    
    print("\n=== All Tests Completed ===")

if __name__ == "__main__":
    main()