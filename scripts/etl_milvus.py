import pymysql
from pymilvus import (
    connections,
    FieldSchema, CollectionSchema, DataType,
    Collection, utility
)
from sentence_transformers import SentenceTransformer
from tqdm import tqdm
import numpy as np
import sys

# Configuration
MYSQL_HOST = 'localhost'
MYSQL_PORT = 3306
MYSQL_USER = 'root'
MYSQL_PASSWORD = '123456'
MYSQL_DB = 'wms_db'

MILVUS_HOST = 'localhost'
MILVUS_PORT = '19530'
COLLECTION_NAME = 'product_embedding'
DIMENSION = 384  # SBERT all-MiniLM-L6-v2 dimension

def connect_mysql():
    try:
        return pymysql.connect(
            host=MYSQL_HOST,
            port=MYSQL_PORT,
            user=MYSQL_USER,
            password=MYSQL_PASSWORD,
            database=MYSQL_DB,
            cursorclass=pymysql.cursors.DictCursor
        )
    except Exception as e:
        print(f"Error connecting to MySQL: {e}")
        sys.exit(1)

def connect_milvus():
    try:
        connections.connect("default", host=MILVUS_HOST, port=MILVUS_PORT)
        print("Connected to Milvus.")
    except Exception as e:
        print(f"Error connecting to Milvus: {e}")
        sys.exit(1)

def create_collection():
    if utility.has_collection(COLLECTION_NAME):
        print(f"Dropping existing collection {COLLECTION_NAME}...")
        utility.drop_collection(COLLECTION_NAME)
    
    fields = [
        FieldSchema(name="id", dtype=DataType.INT64, is_primary=True, auto_id=False),
        FieldSchema(name="embedding", dtype=DataType.FLOAT_VECTOR, dim=DIMENSION)
    ]
    schema = CollectionSchema(fields, "Product/Material embeddings")
    collection = Collection(COLLECTION_NAME, schema)
    print(f"Created collection {COLLECTION_NAME}")
    return collection

def main():
    # 1. Connect
    print("Connecting to services...")
    connect_milvus()
    mysql_conn = connect_mysql()
    
    # 2. Setup Milvus
    collection = create_collection()
    
    # 3. Load Model
    print("Loading SBERT model (all-MiniLM-L6-v2)...")
    try:
        model = SentenceTransformer('all-MiniLM-L6-v2')
    except Exception as e:
        print(f"Error loading model: {e}")
        print("Please ensure sentence-transformers is installed.")
        sys.exit(1)
    
    # 4. Fetch Data
    print("Fetching materials from MySQL...")
    products = []
    try:
        with mysql_conn.cursor() as cursor:
            # Note: Mapping material_name to product_name concept
            cursor.execute("SELECT id, material_name, description FROM material")
            products = cursor.fetchall()
    except Exception as e:
        print(f"Error fetching data: {e}")
        sys.exit(1)
    
    if not products:
        print("No materials found in database.")
        return

    print(f"Found {len(products)} materials. Generating embeddings...")
    
    # Prepare for batch insertion
    batch_ids = []
    batch_vectors = []
    
    batch_size = 100
    for i in tqdm(range(0, len(products), batch_size)):
        batch = products[i:i+batch_size]
        
        # Prepare text: Name + Description
        texts = []
        ids = []
        for p in batch:
            desc = p['description'] if p['description'] else ""
            # Combine name and description for semantic search
            text = f"{p['material_name']} {desc}"
            texts.append(text)
            ids.append(p['id'])
            
        # Vectorize
        vectors = model.encode(texts)
        
        # Normalize vectors (optional but good for cosine similarity / L2)
        # SBERT models usually produce normalized vectors, but let's be safe if we switch models
        # vectors = vectors / np.linalg.norm(vectors, axis=1, keepdims=True)
        
        # Append to main lists (or insert in batches if memory is tight, but here we insert all at once or in chunks)
        # Milvus insert expects columns: [ids, vectors]
        collection.insert([
            ids,
            vectors
        ])
        
    print("Building index...")
    index_params = {
        "metric_type": "L2",
        "index_type": "IVF_FLAT",
        "params": {"nlist": 128}
    }
    collection.create_index(field_name="embedding", index_params=index_params)
    
    print("Loading collection...")
    collection.load()
    
    print("Done! Data loaded into Milvus.")

if __name__ == "__main__":
    main()
