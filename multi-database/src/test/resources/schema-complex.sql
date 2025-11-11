-- 複雜測試資料表結構
-- 模擬真實業務環境的資料表結構和關聯

-- 1. 案件載檔表 (模擬 UPDATE 測試)
CREATE TABLE IF NOT EXISTS tru_case_loadfile (
    case_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    bill_date DATE NOT NULL,
    bill_type VARCHAR(10) NOT NULL,
    load_date DATE NOT NULL,
    load_emp_id VARCHAR(20),
    count_value INTEGER,
    act VARCHAR(1),
    send_date DATE,
    send_emp_id VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. 系統資訊主檔
CREATE TABLE IF NOT EXISTS system_info_mainfile_main (
    ap_id VARCHAR(20) PRIMARY KEY,
    ap_name VARCHAR(200) NOT NULL,
    sys_type VARCHAR(50),
    deldate DATE,
    is_ai VARCHAR(1) DEFAULT 'N',
    dr_level INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. 系統狀態檔
CREATE TABLE IF NOT EXISTS system_info_mainfile (
    ap_id VARCHAR(20) PRIMARY KEY,
    ap_status VARCHAR(20) DEFAULT 'ACTIVE',
    FOREIGN KEY (ap_id) REFERENCES system_info_mainfile_main(ap_id)
);

-- 4. 部門資訊
CREATE TABLE IF NOT EXISTS department_info (
    department_id VARCHAR(10) PRIMARY KEY,
    department_name VARCHAR(100) NOT NULL,
    is_active BOOLEAN DEFAULT TRUE
);

-- 5. 科別資訊
CREATE TABLE IF NOT EXISTS section_info (
    section_id VARCHAR(10) PRIMARY KEY,
    section_name VARCHAR(100) NOT NULL,
    department_id VARCHAR(10),
    FOREIGN KEY (department_id) REFERENCES department_info(department_id)
);

-- 6. 員工資訊
CREATE TABLE IF NOT EXISTS staff_info (
    employee_id VARCHAR(20) PRIMARY KEY,
    employee_name VARCHAR(100) NOT NULL,
    employee_status VARCHAR(20) DEFAULT 'ACTIVE',
    department_id VARCHAR(10),
    section_id VARCHAR(10),
    FOREIGN KEY (department_id) REFERENCES department_info(department_id),
    FOREIGN KEY (section_id) REFERENCES section_info(section_id)
);

-- 7. 系統負責人資訊
CREATE TABLE IF NOT EXISTS system_info_incharge_main (
    incharge_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ap_id VARCHAR(20) NOT NULL,
    employee_id VARCHAR(20) NOT NULL,
    department_id VARCHAR(10),
    section_id VARCHAR(10),
    incharge_type VARCHAR(1) DEFAULT '0',
    FOREIGN KEY (ap_id) REFERENCES system_info_mainfile_main(ap_id),
    FOREIGN KEY (employee_id) REFERENCES staff_info(employee_id),
    FOREIGN KEY (department_id) REFERENCES department_info(department_id),
    FOREIGN KEY (section_id) REFERENCES section_info(section_id)
);

-- 8. 主機資訊主檔
CREATE TABLE IF NOT EXISTS host_info_mainfile_main (
    host_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ap_id VARCHAR(20) NOT NULL,
    server_name VARCHAR(100),
    environment VARCHAR(20),
    sys VARCHAR(50),
    db VARCHAR(50),
    FOREIGN KEY (ap_id) REFERENCES system_info_mainfile_main(ap_id)
);

-- 9. 主機設備資訊
CREATE TABLE IF NOT EXISTS host_info_device_main (
    device_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ap_id VARCHAR(20) NOT NULL,
    device_name VARCHAR(100),
    device_type VARCHAR(50),
    FOREIGN KEY (ap_id) REFERENCES system_info_mainfile_main(ap_id)
);

-- 10. 系統屬性資訊
CREATE TABLE IF NOT EXISTS system_info_property_main (
    property_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ap_id VARCHAR(20) NOT NULL,
    system_property_group VARCHAR(50),
    property_value VARCHAR(200),
    FOREIGN KEY (ap_id) REFERENCES system_info_mainfile_main(ap_id)
);

-- 11. 程式語言資訊
CREATE TABLE IF NOT EXISTS system_info_pg_language_main (
    language_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ap_id VARCHAR(20) NOT NULL,
    language_name VARCHAR(50),
    language_version VARCHAR(20),
    FOREIGN KEY (ap_id) REFERENCES system_info_mainfile_main(ap_id)
);

-- 12. 軟體資訊
CREATE TABLE IF NOT EXISTS system_info_software_main (
    software_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ap_id VARCHAR(20) NOT NULL,
    software_name VARCHAR(100),
    software_version VARCHAR(50),
    FOREIGN KEY (ap_id) REFERENCES system_info_mainfile_main(ap_id)
);

-- 插入測試資料

-- 部門資料
INSERT INTO department_info (department_id, department_name) VALUES
('IT01', '資訊技術部'),
('FIN01', '財務部'),
('HR01', '人力資源部'),
('OPS01', '營運部'),
('DEV01', '開發部');

-- 科別資料
INSERT INTO section_info (section_id, section_name, department_id) VALUES
('IT0101', '系統開發科', 'IT01'),
('IT0102', '系統維運科', 'IT01'),
('FIN0101', '會計科', 'FIN01'),
('HR0101', '招募科', 'HR01'),
('OPS0101', '客服科', 'OPS01');

-- 員工資料
INSERT INTO staff_info (employee_id, employee_name, employee_status, department_id, section_id) VALUES
('E001', '張小明', 'ACTIVE', 'IT01', 'IT0101'),
('E002', '李大華', 'ACTIVE', 'IT01', 'IT0102'),
('E003', '王美麗', 'ACTIVE', 'FIN01', 'FIN0101'),
('E004', '陳志強', 'INACTIVE', 'HR01', 'HR0101'),
('E005', '林雅雯', 'ACTIVE', 'OPS01', 'OPS0101'),
('E006', '黃建國', 'ACTIVE', 'IT01', 'IT0101'),
('E007', '劉淑芬', 'ACTIVE', 'DEV01', NULL);

-- 系統主檔資料
INSERT INTO system_info_mainfile_main (ap_id, ap_name, sys_type, deldate, is_ai, dr_level) VALUES
('APP001', '客戶關係管理系統', 'CRM', NULL, 'N', 1),
('APP002', '財務管理系統', 'FIN', NULL, 'Y', 2),
('APP003', '人力資源系統', 'HR', '2024-12-31', 'N', 1),
('APP004', 'AI 智能分析平台', 'AI', NULL, 'Y', 3),
('APP005', '電商平台', 'EC', NULL, 'N', 2),
('APP006', '內部管理系統', 'ADMIN', NULL, 'N', 1),
('APP007', '過期測試系統', 'TEST', '2023-12-31', 'N', 1);

-- 系統狀態資料
INSERT INTO system_info_mainfile (ap_id, ap_status) VALUES
('APP001', 'ACTIVE'),
('APP002', 'ACTIVE'),
('APP003', 'MAINTENANCE'),
('APP004', 'ACTIVE'),
('APP005', 'ACTIVE'),
('APP006', 'INACTIVE'),
('APP007', 'DEPRECATED');

-- 系統負責人資料
INSERT INTO system_info_incharge_main (ap_id, employee_id, department_id, section_id, incharge_type) VALUES
('APP001', 'E001', 'IT01', 'IT0101', '0'),
('APP001', 'E002', 'IT01', 'IT0102', '1'),
('APP002', 'E003', 'FIN01', 'FIN0101', '0'),
('APP003', 'E004', 'HR01', 'HR0101', '0'),
('APP004', 'E001', 'IT01', 'IT0101', '0'),
('APP004', 'E006', 'IT01', 'IT0101', '1'),
('APP005', 'E005', 'OPS01', 'OPS0101', '0'),
('APP006', 'E007', 'DEV01', NULL, '0'),
('APP007', 'E002', 'IT01', 'IT0102', '0');

-- 主機資訊資料
INSERT INTO host_info_mainfile_main (ap_id, server_name, environment, sys, db) VALUES
('APP001', 'CRM-PROD-01', 'PRODUCTION', 'Linux', 'PostgreSQL'),
('APP001', 'CRM-TEST-01', 'TEST', 'Linux', 'PostgreSQL'),
('APP002', 'FIN-PROD-01', 'PRODUCTION', 'Windows', 'SQL Server'),
('APP003', 'HR-PROD-01', 'PRODUCTION', 'Linux', 'MySQL'),
('APP004', 'AI-PROD-01', 'PRODUCTION', 'Linux', 'MongoDB'),
('APP004', 'AI-DEV-01', 'DEVELOPMENT', 'Linux', 'PostgreSQL'),
('APP005', 'EC-PROD-01', 'PRODUCTION', 'Linux', 'MySQL'),
('APP005', 'EC-STAGE-01', 'STAGING', 'Linux', 'MySQL');

-- 主機設備資料
INSERT INTO host_info_device_main (ap_id, device_name, device_type) VALUES
('APP001', '192.168.1.10', 'Database'),
('APP001', '192.168.1.11', 'Application'),
('APP002', '10.0.1.20', 'Database'),
('APP003', '10.0.1.30', 'Application'),
('APP004', '172.16.1.40', 'AI Server'),
('APP005', '192.168.2.50', 'Web Server'),
('APP005', '192.168.2.51', 'Database');

-- 系統屬性資料
INSERT INTO system_info_property_main (ap_id, system_property_group, property_value) VALUES
('APP001', 'SECURITY', 'High'),
('APP001', 'BACKUP', 'Daily'),
('APP002', 'COMPLIANCE', 'SOX'),
('APP003', 'SECURITY', 'Medium'),
('APP004', 'PERFORMANCE', 'High'),
('APP005', 'SCALABILITY', 'Auto'),
('APP006', 'SECURITY', 'Low');

-- 程式語言資料
INSERT INTO system_info_pg_language_main (ap_id, language_name, language_version) VALUES
('APP001', 'Java', '11'),
('APP001', 'JavaScript', 'ES2020'),
('APP002', 'C#', '.NET 6'),
('APP003', 'PHP', '8.1'),
('APP004', 'Python', '3.9'),
('APP004', 'R', '4.1'),
('APP005', 'Node.js', '16.14'),
('APP006', 'Java', '8');

-- 軟體資訊資料
INSERT INTO system_info_software_main (ap_id, software_name, software_version) VALUES
('APP001', 'Tomcat', '9.0'),
('APP001', 'PostgreSQL', '13.7'),
('APP002', 'IIS', '10'),
('APP002', 'SQL Server', '2019'),
('APP003', 'Apache', '2.4'),
('APP004', 'Docker', '20.10'),
('APP005', 'Nginx', '1.20'),
('APP006', 'WebLogic', '12c');

-- 大量真實測試資料 (模擬生產環境規模)

-- 更多部門資料
INSERT INTO department_info (department_id, department_name) VALUES
('IT02', '資訊安全部'), ('IT03', '網路部'), ('IT04', '資料庫部'),
('FIN02', '預算部'), ('FIN03', '稅務部'), ('FIN04', '投資部'),
('HR02', '薪資部'), ('HR03', '訓練部'), ('HR04', '勞工關係部'),
('OPS02', '品質部'), ('OPS03', '採購部'), ('OPS04', '物流部'),
('DEV02', '前端開發部'), ('DEV03', '後端開發部'), ('DEV04', '測試部'),
('SALE01', '業務部'), ('SALE02', '行銷部'), ('SALE03', '客戶服務部'),
('LEGAL01', '法務部'), ('AUDIT01', '稽核部');

-- 大量科別資料
INSERT INTO section_info (section_id, section_name, department_id) VALUES
('IT0201', '資安監控科', 'IT02'), ('IT0202', '滲透測試科', 'IT02'),
('IT0301', '網路架構科', 'IT03'), ('IT0302', '網路維運科', 'IT03'),
('IT0401', 'DBA科', 'IT04'), ('IT0402', '資料倉儲科', 'IT04'),
('FIN0201', '年度預算科', 'FIN02'), ('FIN0301', '企業稅務科', 'FIN03'),
('HR0201', '薪資計算科', 'HR02'), ('HR0301', '教育訓練科', 'HR03'),
('OPS0201', '品質管制科', 'OPS02'), ('OPS0301', '策略採購科', 'OPS03'),
('DEV0201', 'UI/UX科', 'DEV02'), ('DEV0301', 'API開發科', 'DEV03'),
('SALE0101', '企業業務科', 'SALE01'), ('SALE0201', '數位行銷科', 'SALE02');

-- 大量員工資料 (100+ 員工)
INSERT INTO staff_info (employee_id, employee_name, employee_status, department_id, section_id) VALUES
('E008', '趙大偉', 'ACTIVE', 'IT02', 'IT0201'), ('E009', '錢小芳', 'ACTIVE', 'IT02', 'IT0202'),
('E010', '孫志明', 'ACTIVE', 'IT03', 'IT0301'), ('E011', '李佳恩', 'ACTIVE', 'IT03', 'IT0302'),
('E012', '周雨婷', 'ACTIVE', 'IT04', 'IT0401'), ('E013', '吳承恩', 'ACTIVE', 'IT04', 'IT0402'),
('E014', '鄭成功', 'ACTIVE', 'FIN02', 'FIN0201'), ('E015', '馬雲飛', 'ACTIVE', 'FIN03', 'FIN0301'),
('E016', '蔣介石', 'INACTIVE', 'HR02', 'HR0201'), ('E017', '毛澤東', 'ACTIVE', 'HR03', 'HR0301'),
('E018', '鄧小平', 'ACTIVE', 'OPS02', 'OPS0201'), ('E019', '胡錦濤', 'ACTIVE', 'OPS03', 'OPS0301'),
('E020', '習近平', 'ACTIVE', 'DEV02', 'DEV0201'), ('E021', '溫家寶', 'ACTIVE', 'DEV03', 'DEV0301'),
('E022', '朱鎔基', 'ACTIVE', 'SALE01', 'SALE0101'), ('E023', '江澤民', 'ACTIVE', 'SALE02', 'SALE0201'),
('E024', '李克強', 'ACTIVE', 'LEGAL01', NULL), ('E025', '王岐山', 'ACTIVE', 'AUDIT01', NULL);

-- 生成更多員工 (E026-E100)
INSERT INTO staff_info (employee_id, employee_name, employee_status, department_id, section_id)
SELECT
    CONCAT('E', LPAD(ROW_NUMBER() OVER() + 25, 3, '0')),
    CONCAT('員工_', ROW_NUMBER() OVER() + 25),
    CASE WHEN ROW_NUMBER() OVER() % 10 = 0 THEN 'INACTIVE' ELSE 'ACTIVE' END,
    CASE (ROW_NUMBER() OVER() % 15) + 1
        WHEN 1 THEN 'IT01' WHEN 2 THEN 'IT02' WHEN 3 THEN 'IT03' WHEN 4 THEN 'IT04'
        WHEN 5 THEN 'FIN01' WHEN 6 THEN 'FIN02' WHEN 7 THEN 'FIN03' WHEN 8 THEN 'FIN04'
        WHEN 9 THEN 'HR01' WHEN 10 THEN 'HR02' WHEN 11 THEN 'HR03' WHEN 12 THEN 'HR04'
        WHEN 13 THEN 'OPS01' WHEN 14 THEN 'OPS02' WHEN 15 THEN 'DEV01'
    END,
    NULL
FROM (
    SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION
    SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION
    SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15 UNION
    SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20 UNION
    SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION SELECT 25 UNION
    SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29 UNION SELECT 30 UNION
    SELECT 31 UNION SELECT 32 UNION SELECT 33 UNION SELECT 34 UNION SELECT 35 UNION
    SELECT 36 UNION SELECT 37 UNION SELECT 38 UNION SELECT 39 UNION SELECT 40 UNION
    SELECT 41 UNION SELECT 42 UNION SELECT 43 UNION SELECT 44 UNION SELECT 45 UNION
    SELECT 46 UNION SELECT 47 UNION SELECT 48 UNION SELECT 49 UNION SELECT 50 UNION
    SELECT 51 UNION SELECT 52 UNION SELECT 53 UNION SELECT 54 UNION SELECT 55 UNION
    SELECT 56 UNION SELECT 57 UNION SELECT 58 UNION SELECT 59 UNION SELECT 60 UNION
    SELECT 61 UNION SELECT 62 UNION SELECT 63 UNION SELECT 64 UNION SELECT 65 UNION
    SELECT 66 UNION SELECT 67 UNION SELECT 68 UNION SELECT 69 UNION SELECT 70 UNION
    SELECT 71 UNION SELECT 72 UNION SELECT 73 UNION SELECT 74 UNION SELECT 75
) numbers;

-- 大量系統資料 (50+ 系統)
INSERT INTO system_info_mainfile_main (ap_id, ap_name, sys_type, deldate, is_ai, dr_level) VALUES
('SYS001', '核心銀行系統', 'BANKING', NULL, 'N', 4),
('SYS002', '風險管理平台', 'RISK', NULL, 'Y', 4),
('SYS003', '交易監控系統', 'MONITOR', NULL, 'Y', 3),
('SYS004', '客戶數據平台', 'CDP', NULL, 'Y', 3),
('SYS005', '報表產製系統', 'REPORT', NULL, 'N', 2),
('SYS006', '行動銀行APP', 'MOBILE', NULL, 'Y', 3),
('SYS007', '網路銀行', 'WEB', NULL, 'N', 3),
('SYS008', 'ATM管理系統', 'ATM', NULL, 'N', 2),
('SYS009', '信用卡系統', 'CREDIT', NULL, 'Y', 4),
('SYS010', '外匯交易系統', 'FX', '2024-06-30', 'N', 4);

-- 生成更多系統 (SYS011-SYS050)
INSERT INTO system_info_mainfile_main (ap_id, ap_name, sys_type, deldate, is_ai, dr_level)
SELECT
    CONCAT('SYS', LPAD(ROW_NUMBER() OVER() + 10, 3, '0')),
    CONCAT('系統_', ROW_NUMBER() OVER() + 10, '_',
           CASE (ROW_NUMBER() OVER() % 8) + 1
               WHEN 1 THEN '管理平台'
               WHEN 2 THEN '分析系統'
               WHEN 3 THEN '監控工具'
               WHEN 4 THEN '處理引擎'
               WHEN 5 THEN '資料倉儲'
               WHEN 6 THEN '服務中心'
               WHEN 7 THEN '整合平台'
               WHEN 8 THEN '智能引擎'
           END),
    CASE (ROW_NUMBER() OVER() % 10) + 1
        WHEN 1 THEN 'CRM' WHEN 2 THEN 'ERP' WHEN 3 THEN 'BI' WHEN 4 THEN 'AI'
        WHEN 5 THEN 'IOT' WHEN 6 THEN 'MOBILE' WHEN 7 THEN 'WEB' WHEN 8 THEN 'API'
        WHEN 9 THEN 'BATCH' WHEN 10 THEN 'REALTIME'
    END,
    CASE WHEN ROW_NUMBER() OVER() % 20 = 0 THEN DATE_ADD(CURRENT_DATE, INTERVAL -30 DAY) ELSE NULL END,
    CASE WHEN ROW_NUMBER() OVER() % 3 = 0 THEN 'Y' ELSE 'N' END,
    ((ROW_NUMBER() OVER() % 4) + 1)
FROM (
    SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION
    SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION
    SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15 UNION
    SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20 UNION
    SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION SELECT 25 UNION
    SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29 UNION SELECT 30 UNION
    SELECT 31 UNION SELECT 32 UNION SELECT 33 UNION SELECT 34 UNION SELECT 35 UNION
    SELECT 36 UNION SELECT 37 UNION SELECT 38 UNION SELECT 39 UNION SELECT 40
) numbers;

-- 對應的系統狀態
INSERT INTO system_info_mainfile (ap_id, ap_status)
SELECT ap_id,
       CASE
           WHEN deldate IS NOT NULL THEN 'DEPRECATED'
           WHEN ROW_NUMBER() OVER() % 8 = 0 THEN 'MAINTENANCE'
           WHEN ROW_NUMBER() OVER() % 15 = 0 THEN 'INACTIVE'
           ELSE 'ACTIVE'
       END
FROM system_info_mainfile_main
WHERE ap_id LIKE 'SYS%';

-- 大量系統負責人關聯 (每個系統1-3個負責人)
INSERT INTO system_info_incharge_main (ap_id, employee_id, department_id, section_id, incharge_type)
SELECT
    s.ap_id,
    e.employee_id,
    e.department_id,
    e.section_id,
    CASE WHEN ROW_NUMBER() OVER(PARTITION BY s.ap_id) = 1 THEN '0' ELSE '1' END
FROM system_info_mainfile_main s
CROSS JOIN (
    SELECT employee_id, department_id, section_id,
           ROW_NUMBER() OVER() as rn
    FROM staff_info
    WHERE employee_status = 'ACTIVE'
    ORDER BY employee_id
) e
WHERE e.rn <= 3 AND s.ap_id LIKE 'SYS%';

-- 大量主機資訊 (每個系統1-4台主機)
INSERT INTO host_info_mainfile_main (ap_id, server_name, environment, sys, db)
SELECT
    s.ap_id,
    CONCAT(s.ap_id, '-', env.env_name, '-', LPAD(ROW_NUMBER() OVER(PARTITION BY s.ap_id, env.env_name), 2, '0')),
    env.env_name,
    CASE (RAND() * 4)
        WHEN 0 THEN 'Linux'
        WHEN 1 THEN 'Windows'
        WHEN 2 THEN 'AIX'
        ELSE 'Docker'
    END,
    CASE (RAND() * 5)
        WHEN 0 THEN 'PostgreSQL'
        WHEN 1 THEN 'MySQL'
        WHEN 2 THEN 'Oracle'
        WHEN 3 THEN 'SQL Server'
        ELSE 'MongoDB'
    END
FROM system_info_mainfile_main s
CROSS JOIN (
    SELECT 'PRODUCTION' as env_name UNION
    SELECT 'TEST' UNION
    SELECT 'DEVELOPMENT' UNION
    SELECT 'STAGING'
) env
WHERE s.ap_id LIKE 'SYS%'
  AND RAND() > 0.3; -- 隨機只為部分系統建立主機

-- 案件載檔大量測試資料 (1000+ 筆)
INSERT INTO tru_case_loadfile (bill_date, bill_type, load_date, load_emp_id, count_value, act, send_date, send_emp_id)
SELECT
    DATE_ADD('2024-01-01', INTERVAL (ROW_NUMBER() OVER() % 365) DAY) as bill_date,
    CONCAT(
        CASE (ROW_NUMBER() OVER() % 5) + 1
            WHEN 1 THEN 'A' WHEN 2 THEN 'B' WHEN 3 THEN 'C' WHEN 4 THEN 'D' ELSE 'E'
        END,
        LPAD((ROW_NUMBER() OVER() % 50) + 1, 3, '0')
    ) as bill_type,
    DATE_ADD('2024-01-01', INTERVAL (ROW_NUMBER() OVER() % 365) + 1 DAY) as load_date,
    CASE WHEN ROW_NUMBER() OVER() % 8 = 0 THEN NULL
         ELSE CONCAT('E', LPAD((ROW_NUMBER() OVER() % 100) + 1, 3, '0'))
    END as load_emp_id,
    CASE WHEN ROW_NUMBER() OVER() % 12 = 0 THEN NULL
         ELSE (ROW_NUMBER() OVER() % 1000) + 1
    END as count_value,
    CASE WHEN ROW_NUMBER() OVER() % 15 = 0 THEN NULL
         WHEN ROW_NUMBER() OVER() % 3 = 0 THEN 'Y'
         ELSE 'N'
    END as act,
    CASE WHEN ROW_NUMBER() OVER() % 7 = 0 THEN NULL
         ELSE DATE_ADD('2024-01-01', INTERVAL (ROW_NUMBER() OVER() % 365) + 2 DAY)
    END as send_date,
    CASE WHEN ROW_NUMBER() OVER() % 9 = 0 THEN NULL
         ELSE CONCAT('E', LPAD((ROW_NUMBER() OVER() % 25) + 1, 3, '0'))
    END as send_emp_id
FROM (
    SELECT a.n + b.n*10 + c.n*100 + d.n*1000 as num
    FROM (SELECT 0 n UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) a,
         (SELECT 0 n UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) b,
         (SELECT 0 n UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) c,
         (SELECT 0 n UNION SELECT 1) d
) numbers
WHERE num < 2000;  -- 生成2000筆測試資料

-- 建立索引以提升查詢效能
CREATE INDEX IF NOT EXISTS idx_tru_case_loadfile_dates ON tru_case_loadfile(bill_date, load_date);
CREATE INDEX IF NOT EXISTS idx_tru_case_loadfile_emp ON tru_case_loadfile(load_emp_id, send_emp_id);
CREATE INDEX IF NOT EXISTS idx_system_info_type ON system_info_mainfile_main(sys_type, is_ai);
CREATE INDEX IF NOT EXISTS idx_system_incharge_type ON system_info_incharge_main(incharge_type, employee_id);
CREATE INDEX IF NOT EXISTS idx_host_environment ON host_info_mainfile_main(environment, sys);