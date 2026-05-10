
import mysql.connector
from mysql.connector import Error

def insert_chinese_data():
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
            
            cursor.execute("SET NAMES utf8mb4;")
            
            print("\n删除旧表...")
            tables = ['risk_record', 'alert_record', 'risk_material', 'credit_order', 'borrower_info']
            for table in tables:
                try:
                    cursor.execute(f"DROP TABLE IF EXISTS {table};")
                    print(f"已删除表: {table}")
                except:
                    pass
            
            print("\n创建新表...")
            
            cursor.execute("""
                CREATE TABLE borrower_info (
                    borrower_id BIGINT NOT NULL AUTO_INCREMENT,
                    name VARCHAR(50) NOT NULL,
                    id_card VARCHAR(18),
                    phone VARCHAR(20),
                    annual_income DECIMAL(12,2),
                    total_debt DECIMAL(12,2),
                    occupation VARCHAR(50),
                    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                    PRIMARY KEY (borrower_id),
                    UNIQUE KEY uk_id_card (id_card)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
            """)
            print("已创建表: borrower_info")
            
            cursor.execute("""
                CREATE TABLE credit_order (
                    order_id BIGINT NOT NULL AUTO_INCREMENT,
                    order_no VARCHAR(50) NOT NULL,
                    borrower_id BIGINT,
                    user_id BIGINT NOT NULL,
                    loan_amount DECIMAL(12,2),
                    loan_term INT,
                    interest_rate DECIMAL(6,4),
                    order_status VARCHAR(20),
                    risk_score INT,
                    risk_level VARCHAR(10),
                    stage VARCHAR(10),
                    apply_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                    approve_time DATETIME,
                    approve_user_id BIGINT,
                    remark VARCHAR(500),
                    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    PRIMARY KEY (order_id),
                    UNIQUE KEY uk_order_no (order_no),
                    KEY idx_borrower_id (borrower_id)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
            """)
            print("已创建表: credit_order")
            
            cursor.execute("""
                CREATE TABLE risk_record (
                    record_id BIGINT NOT NULL AUTO_INCREMENT,
                    order_id BIGINT,
                    scene_type VARCHAR(20),
                    risk_score INT,
                    risk_level VARCHAR(10),
                    risk_detail VARCHAR(1000),
                    review_status VARCHAR(20),
                    reviewer_id BIGINT,
                    review_opinion TEXT,
                    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    PRIMARY KEY (record_id)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
            """)
            print("已创建表: risk_record")
            
            cursor.execute("""
                CREATE TABLE alert_record (
                    alert_id BIGINT NOT NULL AUTO_INCREMENT,
                    order_id BIGINT,
                    alert_type VARCHAR(20),
                    alert_level VARCHAR(10),
                    trigger_condition VARCHAR(200),
                    alert_status VARCHAR(20),
                    handler_id BIGINT,
                    handle_opinion TEXT,
                    trigger_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                    handle_time DATETIME,
                    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    PRIMARY KEY (alert_id)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
            """)
            print("已创建表: alert_record")
            
            cursor.execute("""
                CREATE TABLE risk_material (
                    file_id BIGINT NOT NULL AUTO_INCREMENT,
                    order_id BIGINT,
                    file_type VARCHAR(20),
                    file_path VARCHAR(500),
                    file_name VARCHAR(200),
                    parse_status VARCHAR(20) DEFAULT '待解析',
                    parse_result TEXT,
                    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                    PRIMARY KEY (file_id),
                    KEY idx_order_id (order_id)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
            """)
            print("已创建表: risk_material")
            
            print("\n插入中文数据...")
            
            borrowers = [
                ('张三', '110101199001011234', '13800138001', 150000.00, 20000.00, '企业员工'),
                ('李四', '310101198805124321', '13900139002', 300000.00, 80000.00, '公务员'),
                ('王五', '440101199211205678', '13700137003', 80000.00, 10000.00, '个体经营'),
                ('赵六', '510101199503289012', '13600136004', 200000.00, 50000.00, '程序员'),
                ('钱七', '320101198709153456', '13500135005', 500000.00, 150000.00, '企业高管')
            ]
            
            for borrower in borrowers:
                cursor.execute("""
                    INSERT INTO borrower_info (name, id_card, phone, annual_income, total_debt, occupation)
                    VALUES (%s, %s, %s, %s, %s, %s)
                """, borrower)
            print(f"已插入 {len(borrowers)} 条借款人信息")
            
            orders = [
                ('CR2024001', 1, 4, 50000.00, 12, 0.045, '待风控', 68, 'low', '贷前', '2024-01-10 09:00:00'),
                ('CR2024002', 2, 4, 30000.00, 24, 0.050, '已放款', 75, 'low', '贷中', '2024-01-11 14:30:00'),
                ('CR2024003', 3, 4, 100000.00, 36, 0.042, '待风控', 72, 'low', '贷前', '2024-01-16 16:00:00'),
                ('CR2024004', 4, 4, 80000.00, 18, 0.048, '已驳回', 45, 'high', '贷前', '2024-01-18 10:00:00'),
                ('CR2024005', 5, 4, 200000.00, 36, 0.055, '风控中', 55, 'medium', '贷前', '2024-01-20 11:30:00'),
                ('CR2024006', 1, 4, 150000.00, 12, 0.040, '核销待审', 60, 'medium', '贷后', '2024-02-05 09:15:00')
            ]
            
            for order in orders:
                cursor.execute("""
                    INSERT INTO credit_order (order_no, borrower_id, user_id, loan_amount, loan_term, interest_rate, order_status, risk_score, risk_level, stage, apply_time)
                    VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
                """, order)
            print(f"已插入 {len(orders)} 条信贷订单")
            
            risk_records = [
                (1, '贷前', 68, 'low', '{"credit":75,"income":70,"debt":60,"ability":68}', '待审核', None, None),
                (2, '贷前', 75, 'low', '{"credit":90,"income":85,"debt":55,"ability":80}', '已通过', 2, '信用良好，收入稳定'),
                (3, '贷前', 72, 'low', '{"credit":85,"income":78,"debt":62,"ability":75}', '待审核', None, None),
                (4, '贷前', 45, 'high', '{"credit":40,"income":50,"debt":85,"ability":35}', '已驳回', 2, '信用较差，负债过高'),
                (5, '贷前', 55, 'medium', '{"credit":60,"income":55,"debt":70,"ability":50}', '待审核', None, None),
                (6, '贷后', 60, 'medium', '{"credit":65,"income":60,"debt":72,"ability":58}', '待审核', None, None)
            ]
            
            for record in risk_records:
                cursor.execute("""
                    INSERT INTO risk_record (order_id, scene_type, risk_score, risk_level, risk_detail, review_status, reviewer_id, review_opinion)
                    VALUES (%s, %s, %s, %s, %s, %s, %s, %s)
                """, record)
            print(f"已插入 {len(risk_records)} 条风控记录")
            
            alerts = [
                (2, 'overdue', 'medium', '逾期超过7天', '处理中', 2, '正在联系用户', '2024-01-15 10:00:00', None),
                (6, 'score_drop', 'high', '风险评分下降超过15分', '已触发', None, None, '2024-02-06 14:00:00', None)
            ]
            
            for alert in alerts:
                cursor.execute("""
                    INSERT INTO alert_record (order_id, alert_type, alert_level, trigger_condition, alert_status, handler_id, handle_opinion, trigger_time, handle_time)
                    VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s)
                """, alert)
            print(f"已插入 {len(alerts)} 条预警记录")
            
            materials = [
                (1, 'PDF', '/files/id_card_1.pdf', '身份证正反面.pdf', '已解析', '身份证信息解析成功'),
                (1, '图片', '/files/income_proof_1.jpg', '收入证明.jpg', '已解析', '月收入12500元'),
                (2, 'PDF', '/files/id_card_2.pdf', '身份证.pdf', '已解析', '身份证信息解析成功'),
                (3, '图片', '/files/bank_flow_3.jpg', '银行流水.jpg', '待解析', None),
                (5, 'PDF', '/files/asset_proof_5.pdf', '资产证明.pdf', '已解析', '资产估值200万')
            ]
            
            for material in materials:
                cursor.execute("""
                    INSERT INTO risk_material (order_id, file_type, file_path, file_name, parse_status, parse_result)
                    VALUES (%s, %s, %s, %s, %s, %s)
                """, material)
            print(f"已插入 {len(materials)} 条风控材料")
            
            connection.commit()
            print("\n所有数据插入成功！")
            
            print("\n验证信贷订单数据:")
            cursor.execute("SELECT order_no, order_status, stage, loan_amount FROM credit_order;")
            results = cursor.fetchall()
            for row in results:
                print(f"  订单号: {row[0]}, 状态: {row[1]}, 阶段: {row[2]}, 金额: {row[3]}")
            
            print("\n验证借款人数据:")
            cursor.execute("SELECT name, occupation FROM borrower_info;")
            results = cursor.fetchall()
            for row in results:
                print(f"  姓名: {row[0]}, 职业: {row[1]}")
            
            cursor.close()
            connection.close()
            print("\n数据库连接已关闭")
            
    except Error as e:
        print(f"数据库错误: {e}")
    except Exception as e:
        print(f"发生错误: {e}")
        import traceback
        traceback.print_exc()

if __name__ == "__main__":
    insert_chinese_data()
