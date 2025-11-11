# FluentSQL Demos

FluentSQL 示例專案集合，展示如何在真實應用中使用 FluentSQL。

## 📚 示例專案

### 🚀 快速開始

#### [single-database/](single-database/) - 單資料庫完整示例
- **適合**: 初學者、單一資料庫應用
- **資料庫**: PostgreSQL
- **功能**: 完整的 CRUD 操作、動態查詢、事務管理
- **特色**:
  - 用戶、產品、訂單三層架構
  - 動態 SQL `[condition]` 語法示範
  - 事務回滾驗證
  - RESTful API

#### [multi-database/](multi-database/) - 多資料庫企業級示例
- **適合**: 企業應用、金融系統
- **資料庫**: PostgreSQL + MySQL + SQL Server + Oracle
- **功能**: 跨資料庫查詢、獨立事務管理
- **特色**:
  - READ-READ-WRITE 模式 (金融業標準)
  - 獨立事務管理 (每個資料庫可獨立回滾)
  - 完整的回滾測試 (48+ 測試案例)
  - Docker 資料庫設置

---

## 🎯 學習路徑

### 第一步：單資料庫基礎 (30 分鐘)
```bash
cd single-database
mvn spring-boot:run
```
學習：基本 CRUD、動態 SQL、事務管理

### 第二步：多資料庫進階 (1 小時)
```bash
cd multi-database
# 按照 README 設置資料庫
mvn spring-boot:run
```
學習：跨資料庫查詢、獨立事務、金融業模式

---

## 📦 依賴說明

所有 demo 專案使用 Maven Central 已發布的 FluentSQL：

```xml
<dependency>
    <groupId>io.github.audichuang</groupId>
    <artifactId>fluent-sql-core</artifactId>
    <version>1.0.0</version>
</dependency>
```

---

## 🔗 相關連結

- **核心倉庫**: https://github.com/audichuang/fluent-sql
- **Maven Central**: https://central.sonatype.com/artifact/io.github.audichuang/fluent-sql-core
- **文檔**: 參見各個 demo 專案的 README

---

## 💡 貢獻

歡迎提交 Issue 或 Pull Request！

## 📄 授權

MIT License
