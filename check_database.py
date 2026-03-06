import pymysql

# 连接数据库
def check_database():
    try:
        # 连接数据库
        conn = pymysql.connect(
            host='localhost',
            port=3306,
            user='root',
            password='123456',
            database='wms_db'
        )
        
        # 创建游标
        cursor = conn.cursor()
        
        # 查询admin用户
        cursor.execute("SELECT * FROM sys_user WHERE username = 'admin'")
        user = cursor.fetchone()
        
        if user:
            print("Admin user found:")
            print(f"ID: {user[0]}")
            print(f"Username: {user[1]}")
            print(f"Password: {user[2]}")
            print(f"Real Name: {user[3]}")
            print(f"Role: {user[6]}")
            print(f"Status: {user[7]}")
        else:
            print("Admin user not found")
        
        # 关闭游标和连接
        cursor.close()
        conn.close()
        
    except Exception as e:
        print(f"Error: {e}")

if __name__ == "__main__":
    check_database()
