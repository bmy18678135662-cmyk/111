
import mysql.connector
from mysql.connector import Error

def verify_data():
    try:
        connection = mysql.connector.connect(
            host='localhost',
            database='DB_Book',
            user='root',
            password='tvwa379zty88',
            charset='utf8mb4'
        )
        
        if connection.is_connected():
            print("成功连接到数据库\n")
            cursor = connection.cursor()
            
            cursor.execute("SET NAMES utf8mb4;")
            
            print("信贷订单数据:")
            cursor.execute("SELECT order_id, order_no, order_status, stage, loan_amount, apply_time FROM credit_order ORDER BY order_id;")
            results = cursor.fetchall()
            for row in results:
                print(f"  ID: {row[0]}, 订单号: {row[1]}, 状态: {row[2]}, 阶段: {row[3]}, 金额: {row[4]}, 申请时间: {row[5]}")
            
            print("\n借款人信息:")
            cursor.execute("SELECT borrower_id, name, occupation FROM borrower_info ORDER BY borrower_id;")
            results = cursor.fetchall()
            for row in results:
                print(f"  ID: {row[0]}, 姓名: {row[1]}, 职业: {row[2]}")
            
            print("\n风控记录:")
            cursor.execute("SELECT record_id, order_id, scene_type, review_status FROM risk_record ORDER BY record_id;")
            results = cursor.fetchall()
            for row in results:
                print(f"  ID: {row[0]}, 订单ID: {row[1]}, 场景类型: {row[2]}, 审核状态: {row[3]}")
            
            cursor.close()
            connection.close()
            print("\n验证完成！")
            
    except Error as e:
        print(f"数据库错误: {e}")
    except Exception as e:
        print(f"发生错误: {e}")
        import traceback
        traceback.print_exc()

if __name__ == "__main__":
    verify_data()
