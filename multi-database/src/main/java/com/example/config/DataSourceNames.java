package com.example.config;

/**
 * 資料源實例名稱常量
 *
 * 提供類型安全的資料源實例名稱，避免字串硬編碼
 */
public final class DataSourceNames {

    // MySQL 實例
    public static final String MYSQL_MAIN = "mysql-main";

    // PostgreSQL 實例
    public static final String POSTGRESQL_MAIN = "postgresql-main";
    public static final String POSTGRESQL_AI = "postgresql-ai";

    // SQL Server 實例
    public static final String MSSQL_MAIN = "mssql-main";

    // Oracle 實例
    public static final String ORACLE_MAIN = "oracle-main";

    /**
     * 所有可用的資料源實例名稱
     */
    public static final String[] ALL_INSTANCES = {
        MYSQL_MAIN,
        POSTGRESQL_MAIN,
        POSTGRESQL_AI,
        MSSQL_MAIN,
        ORACLE_MAIN
    };

    /**
     * 按資料庫類型分組的實例名稱
     */
    public static final class ByType {
        public static final String[] MYSQL = { MYSQL_MAIN };
        public static final String[] POSTGRESQL = { POSTGRESQL_MAIN, POSTGRESQL_AI };
        public static final String[] MSSQL = { MSSQL_MAIN };
        public static final String[] ORACLE = { ORACLE_MAIN };
    }

    /**
     * 主要實例（每種類型的預設實例）
     */
    public static final class Primary {
        public static final String MYSQL = MYSQL_MAIN;
        public static final String POSTGRESQL = POSTGRESQL_MAIN;
        public static final String MSSQL = MSSQL_MAIN;
        public static final String ORACLE = ORACLE_MAIN;
    }

    /**
     * 實例描述資訊
     */
    public static final class Description {
        public static final String MYSQL_MAIN_DESC = "MySQL 主資料庫 (localhost:3307/test_db)";
        public static final String POSTGRESQL_MAIN_DESC = "PostgreSQL 主資料庫 (192.168.31.247:5444/fluent_test_db)";
        public static final String POSTGRESQL_AI_DESC = "PostgreSQL AI 資料庫 (192.168.31.105:5444/fluent_sql_test)";
        public static final String MSSQL_MAIN_DESC = "SQL Server 主資料庫 (192.168.31.247:1433/test_db)";
        public static final String ORACLE_MAIN_DESC = "Oracle 主資料庫 (192.168.31.247:1521/XEPDB1)";

        /**
         * 取得實例描述
         */
        public static String getDescription(String instanceName) {
            return switch (instanceName) {
                case MYSQL_MAIN -> MYSQL_MAIN_DESC;
                case POSTGRESQL_MAIN -> POSTGRESQL_MAIN_DESC;
                case POSTGRESQL_AI -> POSTGRESQL_AI_DESC;
                case MSSQL_MAIN -> MSSQL_MAIN_DESC;
                case ORACLE_MAIN -> ORACLE_MAIN_DESC;
                default -> "未知實例: " + instanceName;
            };
        }
    }

    /**
     * 檢查實例名稱是否有效
     */
    public static boolean isValidInstance(String instanceName) {
        if (instanceName == null) return false;
        for (String instance : ALL_INSTANCES) {
            if (instance.equals(instanceName)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 根據資料庫類型取得所有實例
     */
    public static String[] getInstancesByType(String dbType) {
        if (dbType == null) return new String[0];

        return switch (dbType.toLowerCase()) {
            case "mysql" -> ByType.MYSQL;
            case "postgresql" -> ByType.POSTGRESQL;
            case "mssql" -> ByType.MSSQL;
            case "oracle" -> ByType.ORACLE;
            default -> new String[0];
        };
    }

    /**
     * 根據資料庫類型取得主要實例
     */
    public static String getPrimaryInstanceByType(String dbType) {
        if (dbType == null) return null;

        return switch (dbType.toLowerCase()) {
            case "mysql" -> Primary.MYSQL;
            case "postgresql" -> Primary.POSTGRESQL;
            case "mssql" -> Primary.MSSQL;
            case "oracle" -> Primary.ORACLE;
            default -> null;
        };
    }

    private DataSourceNames() {
        // 防止實例化
    }
}