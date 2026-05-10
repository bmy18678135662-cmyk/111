CREATE TABLE IF NOT EXISTS borrower_info (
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS risk_material (
  file_id BIGINT NOT NULL AUTO_INCREMENT,
  order_id BIGINT,
  file_type VARCHAR(20),
  file_path VARCHAR(500),
  file_name VARCHAR(200),
  parse_status VARCHAR(20) DEFAULT 'pending',
  parse_result TEXT,
  upload_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  upload_user_id BIGINT,
  file_size BIGINT,
  PRIMARY KEY (file_id),
  KEY idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

ALTER TABLE credit_order ADD COLUMN borrower_id BIGINT AFTER order_no;
ALTER TABLE credit_order ADD COLUMN loan_amount DECIMAL(12,2) AFTER borrower_id;
ALTER TABLE credit_order ADD COLUMN loan_term INT AFTER loan_amount;
ALTER TABLE credit_order ADD COLUMN interest_rate DECIMAL(6,4) AFTER loan_term;
ALTER TABLE credit_order ADD COLUMN order_status VARCHAR(20) AFTER status;
ALTER TABLE credit_order ADD COLUMN risk_score INT AFTER order_status;
ALTER TABLE credit_order ADD COLUMN risk_level VARCHAR(10) AFTER risk_score;
ALTER TABLE credit_order ADD COLUMN stage VARCHAR(10) AFTER risk_level;
ALTER TABLE credit_order ADD KEY idx_borrower_id (borrower_id);

INSERT INTO borrower_info (name, id_card, phone, annual_income, total_debt, occupation) VALUES
('Zhang Wei', '110101199001011234', '13800138001', 120000.00, 30000.00, 'Engineer'),
('Li Ming', '110102198502155678', '13900139002', 80000.00, 15000.00, 'Teacher'),
('Wang Fang', '110103199203209012', '13700137003', 150000.00, 50000.00, 'Manager'),
('Chen Yu', '110104198804253456', '13600136004', 95000.00, 20000.00, 'Doctor'),
('Liu Jie', '110105199505307890', '13500135005', 60000.00, 5000.00, 'Student');

INSERT INTO credit_order (order_no, borrower_id, loan_amount, loan_term, interest_rate, order_status, risk_score, risk_level, stage, user_id, order_type, amount, term, status, apply_time) VALUES
('CR2024001', 1, 50000.00, 12, 0.0450, 'pending', 85, 'low', 'pre', 1, 'personal', 50000.00, 12, 'pending', NOW()),
('CR2024002', 2, 30000.00, 24, 0.0500, 'approved', 78, 'medium', 'middle', 1, 'personal', 30000.00, 24, 'approved', NOW()),
('CR2024003', 3, 100000.00, 36, 0.0420, 'pending', 92, 'low', 'pre', 1, 'business', 100000.00, 36, 'pending', NOW()),
('CR2024004', 4, 80000.00, 18, 0.0480, 'rejected', 65, 'high', 'pre', 1, 'personal', 80000.00, 18, 'rejected', NOW()),
('CR2024005', 5, 20000.00, 6, 0.0550, 'pending', 88, 'low', 'pre', 1, 'personal', 20000.00, 6, 'pending', NOW());