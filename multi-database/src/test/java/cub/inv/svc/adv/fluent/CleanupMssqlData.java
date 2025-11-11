package io.github.audichuang.fluentsql;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

public class CleanupMssqlData extends BaseFluentSqlTest {

    @Autowired
    private FluentSql fluentSql;

    private static final String MSSQL = "mssql";

    @Test
    @Transactional("transactionManagerMssql")
    public void cleanupTestData() {
        System.out.println("======================================");
        System.out.println("開始清理 SQL Server 測試資料...");
        System.out.println("======================================");

        // 刪除所有測試資料
        int deleted = fluentSql.from(MSSQL)
                .nativeSql("DELETE FROM users WHERE username LIKE '%rollback%' OR username LIKE '%Bulk User%' OR username LIKE '%Test%' OR id >= 9000")
                .execute();

        System.out.println("✓ 已刪除 " + deleted + " 筆測試記錄");
        System.out.println("======================================");
        System.out.println("清理完成！");
        System.out.println("======================================");
    }
}
