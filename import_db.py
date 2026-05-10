import pymysql
import sys

db_config = {
    'host': 'localhost',
    'user': 'root',
    'password': 'tvwa379zty88',
    'charset': 'utf8mb4'
}

sql_file = r'c:\Users\bmy00\Desktop\图书管理系统\数据库\db_book.sql'

try:
    conn = pymysql.connect(**db_config)
    cursor = conn.cursor()

    print("成功连接MySQL")

    # 创建数据库
    cursor.execute("CREATE DATABASE IF NOT EXISTS DB_Book CHARACTER SET utf8 COLLATE utf8_general_ci")
    cursor.execute("USE DB_Book")
    print("数据库DB_Book已创建/选中")

    # 读取SQL文件
    with open(sql_file, 'r', encoding='utf-8') as f:
        content = f.read()

    # 按行处理，识别SQL语句
    statements = []
    current_stmt = []
    in_string = False
    string_char = ''
    i = 0

    while i < len(content):
        char = content[i]

        # 处理字符串
        if char in ('"', "'") and not in_string:
            in_string = True
            string_char = char
            current_stmt.append(char)
        elif char == string_char and in_string:
            in_string = False
            current_stmt.append(char)
        # 处理注释
        elif char == '-' and not in_string and i + 1 < len(content) and content[i + 1] == '-':
            # 跳过到行尾
            while i < len(content) and content[i] != '\n':
                i += 1
            continue
        # 处理分号（SQL语句结束）
        elif char == ';' and not in_string:
            stmt = ''.join(current_stmt).strip()
            if stmt:
                statements.append(stmt)
            current_stmt = []
        else:
            current_stmt.append(char)

        i += 1

    # 处理最后一条语句（如果没有分号）
    if current_stmt:
        stmt = ''.join(current_stmt).strip()
        if stmt and not stmt.startswith('--'):
            statements.append(stmt)

    print(f"共解析到 {len(statements)} 条SQL语句")

    # 执行每条语句
    success = 0
    errors = 0
    for idx, stmt in enumerate(statements):
        if stmt.strip() and not stmt.strip().startswith('--'):
            try:
                cursor.execute(stmt)
                success += 1
                if idx % 10 == 0:
                    print(f"已执行 {idx}/{len(statements)} 条语句")
            except Exception as e:
                errors += 1
                if errors <= 5:  # 只显示前5个错误
                    print(f"执行语句 {idx} 出错: {str(e)[:100]}")

    conn.commit()
    print(f"\n执行完成！成功: {success}, 失败: {errors}")

    # 显示表
    cursor.execute("SHOW TABLES")
    tables = cursor.fetchall()
    print(f"\n数据库中的表: {[t[0] for t in tables]}")

    # 显示记录数
    for table in tables:
        cursor.execute(f"SELECT COUNT(*) FROM {table[0]}")
        count = cursor.fetchone()[0]
        print(f"  {table[0]}: {count} 条记录")

    cursor.close()
    conn.close()
    print("\n数据库导入完成！")

except Exception as e:
    print(f"错误: {e}")
    import traceback
    traceback.print_exc()
