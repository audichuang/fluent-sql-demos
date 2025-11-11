-- 效能壓力測試 SQL
-- 測試 FluentSQL 處理超複雜查詢的穩定性和效能

WITH recursive_hierarchy AS (
    -- 遞迴 CTE：部門層級結構
    SELECT
        department_id,
        department_name,
        department_id as root_dept,
        1 as level
    FROM department_info
    WHERE department_id IN ('IT01', 'FIN01', 'HR01')

    UNION ALL

    SELECT
        d.department_id,
        d.department_name,
        rh.root_dept,
        rh.level + 1
    FROM department_info d
    JOIN recursive_hierarchy rh ON d.department_id = rh.department_id
    WHERE rh.level < 3
),
complex_aggregations AS (
    -- 複雜聚合計算
    SELECT
        s.ap_id,
        s.ap_name,
        s.sys_type,
        COUNT(DISTINCT sii.employee_id) as unique_employees,
        COUNT(DISTINCT him.host_id) as host_count,
        COUNT(DISTINCT hid.device_id) as device_count,
        COUNT(DISTINCT sip.property_id) as property_count,
        COUNT(DISTINCT sipl.language_id) as language_count,
        COUNT(DISTINCT sism.software_id) as software_count,

        -- 條件聚合
        COUNT(CASE WHEN him.environment = 'PRODUCTION' THEN 1 END) as prod_hosts,
        COUNT(CASE WHEN him.environment = 'TEST' THEN 1 END) as test_hosts,
        COUNT(CASE WHEN si.employee_status = 'ACTIVE' THEN 1 END) as active_employees,

        -- 字串聚合
        STRING_AGG(DISTINCT him.environment, ', ') as environments,
        STRING_AGG(DISTINCT him.sys, ', ') as systems,
        STRING_AGG(DISTINCT him.db, ', ') as databases,

        -- 統計函數
        MIN(s.dr_level) as min_dr_level,
        MAX(s.dr_level) as max_dr_level,
        AVG(s.dr_level) as avg_dr_level,

        -- 視窗函數
        ROW_NUMBER() OVER (PARTITION BY s.sys_type ORDER BY COUNT(DISTINCT sii.employee_id) DESC) as type_rank,
        DENSE_RANK() OVER (ORDER BY s.dr_level DESC) as dr_rank,

        -- 子查詢聚合
        (SELECT COUNT(*) FROM tru_case_loadfile tcl
         WHERE tcl.load_emp_id IN (
             SELECT employee_id FROM system_info_incharge_main
             WHERE ap_id = s.ap_id
         )) as related_cases

    FROM system_info_mainfile_main s
    LEFT JOIN system_info_incharge_main sii ON s.ap_id = sii.ap_id
    LEFT JOIN staff_info si ON sii.employee_id = si.employee_id
    LEFT JOIN host_info_mainfile_main him ON s.ap_id = him.ap_id
    LEFT JOIN host_info_device_main hid ON s.ap_id = hid.ap_id
    LEFT JOIN system_info_property_main sip ON s.ap_id = sip.ap_id
    LEFT JOIN system_info_pg_language_main sipl ON s.ap_id = sipl.ap_id
    LEFT JOIN system_info_software_main sism ON s.ap_id = sism.ap_id

    WHERE 1=1
    [ AND s.ap_id LIKE :APID ]
    [ AND s.sys_type = :SYS_TYPE ]
    [ AND s.is_ai = :IS_AI ]
    [ AND him.environment = :ENVIRONMENT ]
    [ AND si.employee_status = :EMPLOYEE_STATUS ]
    [ AND s.dr_level >= :MIN_DR_LEVEL ]
    [ AND s.dr_level <= :MAX_DR_LEVEL ]

    GROUP BY s.ap_id, s.ap_name, s.sys_type, s.dr_level
    HAVING COUNT(DISTINCT sii.employee_id) > 0
    [ AND COUNT(DISTINCT him.host_id) >= :MIN_HOST_COUNT ]
    [ AND COUNT(DISTINCT him.host_id) <= :MAX_HOST_COUNT ]
),
final_stats AS (
    -- 最終統計
    SELECT
        COUNT(*) as total_systems,
        SUM(unique_employees) as total_employees,
        SUM(host_count) as total_hosts,
        SUM(device_count) as total_devices,
        AVG(avg_dr_level) as overall_avg_dr_level,
        MAX(related_cases) as max_related_cases
    FROM complex_aggregations
    WHERE 1=1
    [ AND type_rank <= :TOP_N_SYSTEMS ]
    [ AND dr_rank <= :TOP_DR_RANK ]
)
SELECT
    ca.*,
    fs.total_systems,
    fs.total_employees,
    fs.total_hosts,
    fs.total_devices,
    fs.overall_avg_dr_level,
    fs.max_related_cases,

    -- 百分比計算
    ROUND((ca.unique_employees * 100.0 / NULLIF(fs.total_employees, 0)), 2) as employee_percentage,
    ROUND((ca.host_count * 100.0 / NULLIF(fs.total_hosts, 0)), 2) as host_percentage,

    -- 動態分類
    CASE
        WHEN ca.avg_dr_level >= 4 THEN 'Critical'
        WHEN ca.avg_dr_level >= 3 THEN 'High'
        WHEN ca.avg_dr_level >= 2 THEN 'Medium'
        ELSE 'Low'
    END as criticality_level

FROM complex_aggregations ca
CROSS JOIN final_stats fs
WHERE 1=1
    [ AND ca.sys_type = :FILTER_SYS_TYPE ]
    [ AND ca.unique_employees >= :MIN_EMPLOYEES ]
    [ AND ca.host_count >= :MIN_HOSTS ]
    [ AND ca.type_rank <= :RANK_LIMIT ]
    [ AND ca.environments LIKE :ENV_PATTERN ]

ORDER BY :ORDER_BY
    [OFFSET :OFFSET]
    [LIMIT :PAGESIZE]