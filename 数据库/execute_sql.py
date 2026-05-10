
import mysql.connector
from mysql.connector import Error
import sys
import os

def connect_and_execute():
    try:
        connection = mysql.connector.connect(
            host='localhost',
            database='DB_Book',
            user='root',
            password='tvwa379zty88',
            charset='utf8mb4'
        )
        
        if connection.is_connected():
            print("成功连接到数据库")
            cursor = connection.cursor()
            
            with open(r'c:\Users\bmy00\Desktop\图书管理系统\数据库\fix_encoding.sql', 'r', encoding='utf-8') as file:
                sql_content = file.read()
            
            cursor.execute("SET NAMES utf8mb4;")
            
            statements = []
            current_statement = ""
            delimiter = ';'
            
            for line in sql_content.splitlines():
                line = line.strip()
                if line and not line.startswith('--'):
                    if line.upper().startswith('DELIMITER'):
                        if current_statement.strip():
                            statements.append(current_statement)
                        delimiter = line.split()[1] if len(line.split()) > 1 else ';'
                        current_statement = ""
                    else:
                        current_statement += line + "\n"
                        if delimiter in current_statement:
                            parts = current_statement.split(delimiter)
                            for i in range(len(parts) - 1):
                                stmt = parts[i].strip()
                                if stmt:
                                    statements.append(stmt)
                            current_statement = parts[-1]
            
            if current_statement.strip():
                statements.append(current_statement)
            
            for statement in statements:
                stmt = statement.strip()
                if stmt:
                    try:
                        cursor.execute(stmt)
                        print(f"执行成功: {stmt[:50]}..." if len(stmt) > 50 else f"执行成功: {stmt}")
                    except Error as e:
                        print(f"执行语句时出错: {e}")
                        print(f"问题语句: {stmt[:100]}")
            
            connection.commit()
            print("\n所有SQL语句执行完成！")
            
            cursor.execute("SELECT order_no, order_status, stage, loan_amount FROM credit_order LIMIT 3;")
            results = cursor.fetchall()
            print("\n验证数据:")
            for row in results:
                print(row)
            
            cursor.close()
            connection.close()
            print("\n数据库连接已关闭")
            
    except Error as e:
        print(f"数据库错误: {e}")
    except Exception as e:
        print(f"发生错误: {e}")

if __name__ == "__main__":
    connect_and_execute()
