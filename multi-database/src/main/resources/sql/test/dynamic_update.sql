-- 動態 UPDATE 語法測試
-- 模擬真實業務中複雜的條件式更新需求
-- 測試 SET 和 WHERE 的條件判斷處理

UPDATE tru_case_loadfile
SET bill_date = bill_date
   ,bill_type = bill_type
   ,load_date = load_date
   [ ,load_emp_id = :SET_LOAD_EMP_ID ]
   [ ,count_value = :SET_COUNT ]
   [ ,act = :SET_ACT ]
   [ ,send_date = :SET_SEND_DATE ]
   [ ,send_emp_id = :SET_SEND_EMP_ID ]
   [ ,updated_at = CURRENT_TIMESTAMP ]
WHERE 1 = 1
   [ AND bill_date = :WHERE_BILL_DATE ]
   [ AND bill_type = :WHERE_BILL_TYPE ]
   [ AND load_date = :WHERE_LOAD_DATE ]
   [ AND load_emp_id = :WHERE_LOAD_EMP_ID ]
   [ AND count_value = :WHERE_COUNT ]
   [ AND 'Y' = :WHERE_ACT_NULL AND act IS NULL ]
   [ AND act = :WHERE_ACT ]
   [ AND send_date = :WHERE_SEND_DATE ]
   [ AND send_emp_id = :WHERE_SEND_EMP_ID ]
   [ AND case_id = :WHERE_CASE_ID ]