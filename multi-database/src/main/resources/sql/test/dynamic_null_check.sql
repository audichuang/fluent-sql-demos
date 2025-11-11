-- 動態 NULL 檢查測試 SQL
-- 測試複雜的 NULL 條件判斷邏輯

SELECT
    case_id,
    bill_date,
    bill_type,
    load_date,
    load_emp_id,
    count_value,
    act,
    send_date,
    send_emp_id
FROM tru_case_loadfile
WHERE 1=1
    [ AND bill_date >= :START_DATE ]
    [ AND bill_date <= :END_DATE ]
    [ AND bill_type IN (:BILL_TYPES) ]
    [ AND load_emp_id = :LOAD_EMP_ID ]
    [ AND count_value >= :MIN_COUNT ]
    [ AND count_value <= :MAX_COUNT ]
    [ AND 'Y' = :CHECK_NULL_ACT AND act IS NULL ]
    [ AND 'Y' = :CHECK_NOT_NULL_ACT AND act IS NOT NULL ]
    [ AND act = :ACT_VALUE ]
    [ AND 'Y' = :CHECK_NULL_SEND_DATE AND send_date IS NULL ]
    [ AND 'Y' = :CHECK_NOT_NULL_SEND_DATE AND send_date IS NOT NULL ]
    [ AND send_date >= :SEND_START_DATE ]
    [ AND send_date <= :SEND_END_DATE ]
    [ AND send_emp_id = :SEND_EMP_ID ]
ORDER BY :ORDER_BY