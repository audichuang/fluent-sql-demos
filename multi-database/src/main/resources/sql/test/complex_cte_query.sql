-- 複雜 CTE 查詢測試 SQL
-- 模擬真實業務中的複雜 WITH 子句、多重 JOIN、聚合與分頁
-- 測試 FluentSQL 對大型查詢的處理能力

WITH base_data AS (
    SELECT
        sim.ap_id,
        sim.ap_name,
        STRING_AGG(DISTINCT di.department_id, '、') as department_id,
        STRING_AGG(DISTINCT di.department_name, '、') as department_name,
        STRING_AGG(DISTINCT sec.section_name, '、') as section_name,
        STRING_AGG(DISTINCT sii.employee_id, '、') as employee_id,
        STRING_AGG(DISTINCT si.employee_name, '、') as employee_name,
        MAX(CASE
                WHEN sim.deldate IS NULL THEN 'N'
                WHEN sim.deldate <= CURRENT_DATE THEN 'Y'
                ELSE 'N'
            END) as is_expired,
        MAX(si.employee_status) as employee_status,
        sim.sys_type,
        sys.ap_status,
        sim.is_ai,
        sim.dr_level
    FROM system_info_mainfile_main sim
             -- 核心JOIN：將必要的JOIN放在前面，確保最佳執行計劃
             JOIN system_info_mainfile sys ON sys.ap_id = sim.ap_id
             JOIN system_info_incharge_main sii ON sii.ap_id = sim.ap_id AND sii.incharge_type = '0'
        -- 其他必要的JOIN
             LEFT JOIN staff_info si ON si.employee_id = sii.employee_id
             LEFT JOIN department_info di ON di.department_id = sii.department_id
             LEFT JOIN section_info sec ON sec.section_id = sii.section_id

        -- 條件式JOIN：根據查詢參數動態決定是否需要JOIN
             LEFT JOIN host_info_mainfile_main him ON him.ap_id = sim.ap_id
             LEFT JOIN host_info_device_main hid ON hid.ap_id = sim.ap_id
             LEFT JOIN system_info_property_main sip ON sip.ap_id = sim.ap_id
             LEFT JOIN system_info_pg_language_main sipl ON sipl.ap_id = sim.ap_id
             LEFT JOIN system_info_software_main sism ON sism.ap_id = sim.ap_id

    WHERE 1=1
    [ AND sim.ap_id LIKE :APID ]
    [ AND him.environment = :ENVIRONMENT ]
    [ AND sim.ap_name LIKE :AP_NAME ]
    [ AND di.department_id = :DEPARTMENT_ID ]
    [ AND sec.section_id = :SECTION_ID ]
    [ AND sii.employee_id = :INCHARGE ]
    [ AND him.server_name LIKE :SERVER_NAME ]
    [ AND hid.device_name LIKE :IP ]
    [ AND sip.system_property_group = :SYSTEM_PROPERTY_GROUP ]
    [ AND sim.dr_level = :DR_LEVEL ]
    [ AND sipl.language_name = :PG_LANGUAGE ]
    [ AND him.sys = :SYS ]
    [ AND him.db = :DB ]
    [ AND sism.software_name = :SOFTWARE ]
    [ AND sim.is_ai = :IS_AI ]
    [ AND sys.ap_status = :AP_STATUS ]
GROUP BY
    sim.ap_id,
    sim.ap_name,
    sim.sys_type,
    sys.ap_status,
    sim.is_ai,
    sim.dr_level
    ),
    count_data AS (
SELECT COUNT(*) as total_count
FROM base_data
WHERE 1=1
    [ AND is_expired = :IS_EXPIRED ]
    [ AND employee_status = :EMPLOYEE_STATUS ]
    [ AND sys_type = :SYS_TYPE ]
    [ AND ap_status = :STATUS ]
    ),
    -- 額外的統計 CTE
    summary_stats AS (
        SELECT
            COUNT(CASE WHEN is_ai = 'Y' THEN 1 END) as ai_system_count,
            COUNT(CASE WHEN is_expired = 'Y' THEN 1 END) as expired_system_count,
            COUNT(CASE WHEN ap_status = 'ACTIVE' THEN 1 END) as active_system_count,
            AVG(dr_level) as avg_dr_level
        FROM base_data
        WHERE 1=1
        [ AND is_expired = :IS_EXPIRED ]
        [ AND employee_status = :EMPLOYEE_STATUS ]
    )
SELECT
    b.*,
    c.total_count,
    s.ai_system_count,
    s.expired_system_count,
    s.active_system_count,
    s.avg_dr_level
FROM
    base_data b
        CROSS JOIN count_data c
        CROSS JOIN summary_stats s
WHERE 1=1
    [ AND b.is_expired = :IS_EXPIRED ]
    [ AND b.employee_status = :EMPLOYEE_STATUS ]
    [ AND b.sys_type = :SYS_TYPE ]
    [ AND b.ap_status = :STATUS ]
    [ AND b.is_ai = :AI_FILTER ]
    [ AND b.dr_level >= :MIN_DR_LEVEL ]
    [ AND b.dr_level <= :MAX_DR_LEVEL ]
ORDER BY :ORDER_BY
    [OFFSET :OFFSET]
    [LIMIT :PAGESIZE]