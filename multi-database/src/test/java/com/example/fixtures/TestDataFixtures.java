package com.example.fixtures;

import com.example.dto.request.UserCreateRequest;
import com.example.dto.request.UserSearchRequest;
import com.example.dto.request.UserUpdateRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 測試數據工廠類，提供各種預定義的測試對象
 */
public class TestDataFixtures {

    // =============== User Create Request Fixtures ===============

    public static UserCreateRequest validUserCreateRequest() {
        UserCreateRequest request = new UserCreateRequest();
        request.setUsername("test_user_" + System.currentTimeMillis());
        request.setEmail("test" + System.currentTimeMillis() + "@example.com");
        request.setFullName("Test User");
        request.setAge(25);
        request.setIsActive(true);
        request.setBalance(new BigDecimal("1000.00"));
        request.setPhoneNumber("+886-912-345-678");
        request.setDateOfBirth(LocalDate.of(1998, 5, 15));
        request.setCity("台北市");
        request.setCountry("台灣");
        request.setBio("This is a test user");
        return request;
    }

    public static UserCreateRequest adminUserCreateRequest() {
        UserCreateRequest request = new UserCreateRequest();
        request.setUsername("admin_" + System.currentTimeMillis());
        request.setEmail("admin" + System.currentTimeMillis() + "@company.com");
        request.setFullName("System Administrator");
        request.setAge(35);
        request.setIsActive(true);
        request.setBalance(new BigDecimal("100000.00"));
        request.setPhoneNumber("+886-2-1234-5678");
        request.setDateOfBirth(LocalDate.of(1988, 8, 15));
        request.setCity("台北市");
        request.setCountry("台灣");
        request.setBio("系統管理員，負責用戶管理和系統維護");
        return request;
    }

    public static UserCreateRequest inactiveUserCreateRequest() {
        UserCreateRequest request = new UserCreateRequest();
        request.setUsername("inactive_" + System.currentTimeMillis());
        request.setEmail("inactive" + System.currentTimeMillis() + "@example.com");
        request.setFullName("Inactive User");
        request.setAge(40);
        request.setIsActive(false);
        request.setBalance(new BigDecimal("0.00"));
        request.setPhoneNumber("+886-987-654-321");
        request.setDateOfBirth(LocalDate.of(1983, 12, 5));
        request.setCity("高雄市");
        request.setCountry("台灣");
        request.setBio("非活躍用戶，已停用但保留記錄");
        return request;
    }

    public static UserCreateRequest minAgeUserCreateRequest() {
        UserCreateRequest request = new UserCreateRequest();
        request.setUsername("minage_" + System.currentTimeMillis());
        request.setEmail("minage" + System.currentTimeMillis() + "@example.com");
        request.setFullName("Minimum Age User");
        request.setAge(18);
        request.setIsActive(true);
        request.setBalance(new BigDecimal("500.00"));
        return request;
    }

    public static UserCreateRequest maxAgeUserCreateRequest() {
        UserCreateRequest request = new UserCreateRequest();
        request.setUsername("maxage_" + System.currentTimeMillis());
        request.setEmail("maxage" + System.currentTimeMillis() + "@example.com");
        request.setFullName("Maximum Age User");
        request.setAge(120);
        request.setIsActive(true);
        request.setBalance(new BigDecimal("50000.00"));
        return request;
    }

    public static UserCreateRequest invalidUserCreateRequest() {
        UserCreateRequest request = new UserCreateRequest();
        request.setUsername("ab"); // Too short
        request.setEmail("invalid-email"); // Invalid format
        request.setAge(17); // Under minimum
        request.setBalance(new BigDecimal("-100.00")); // Negative balance
        return request;
    }

    // =============== User Update Request Fixtures ===============

    public static UserUpdateRequest validUserUpdateRequest() {
        UserUpdateRequest request = new UserUpdateRequest();
        request.setFullName("Updated User Name");
        request.setAge(30);
        request.setBalance(new BigDecimal("2000.00"));
        request.setCity("新竹市");
        request.setBio("Updated user bio");
        return request;
    }

    public static UserUpdateRequest promotionUpdateRequest() {
        UserUpdateRequest request = new UserUpdateRequest();
        request.setFullName("John Doe (Senior Developer)");
        request.setBalance(new BigDecimal("8000.00"));
        request.setBio("資深軟體開發工程師，專精於後端API開發和系統架構設計");
        return request;
    }

    public static UserUpdateRequest deactivationUpdateRequest() {
        UserUpdateRequest request = new UserUpdateRequest();
        request.setIsActive(false);
        request.setBalance(new BigDecimal("0.00"));
        request.setBio("帳號已停用");
        return request;
    }

    public static UserUpdateRequest emptyUpdateRequest() {
        return new UserUpdateRequest(); // All fields null
    }

    public static UserUpdateRequest invalidUpdateRequest() {
        UserUpdateRequest request = new UserUpdateRequest();
        request.setUsername("x"); // Too short
        request.setEmail("bad-email"); // Invalid format
        request.setAge(15); // Under minimum
        return request;
    }

    // =============== User Search Request Fixtures ===============

    public static UserSearchRequest emptySearchRequest() {
        return new UserSearchRequest(); // Return all users
    }

    public static UserSearchRequest activeUsersSearchRequest() {
        UserSearchRequest request = new UserSearchRequest();
        request.setIsActive(true);
        return request;
    }

    public static UserSearchRequest inactiveUsersSearchRequest() {
        UserSearchRequest request = new UserSearchRequest();
        request.setIsActive(false);
        return request;
    }

    public static UserSearchRequest ageRangeSearchRequest() {
        UserSearchRequest request = new UserSearchRequest();
        request.setMinAge(25);
        request.setMaxAge(35);
        return request;
    }

    public static UserSearchRequest usernameSearchRequest(String username) {
        UserSearchRequest request = new UserSearchRequest();
        request.setUsername(username);
        return request;
    }

    public static UserSearchRequest emailSearchRequest(String email) {
        UserSearchRequest request = new UserSearchRequest();
        request.setEmail(email);
        return request;
    }

    public static UserSearchRequest citySearchRequest(String city) {
        UserSearchRequest request = new UserSearchRequest();
        request.setCity(city);
        return request;
    }

    public static UserSearchRequest balanceRangeSearchRequest() {
        UserSearchRequest request = new UserSearchRequest();
        request.setMinBalance(new BigDecimal("1000.00"));
        request.setMaxBalance(new BigDecimal("10000.00"));
        return request;
    }

    public static UserSearchRequest complexSearchRequest() {
        UserSearchRequest request = new UserSearchRequest();
        request.setMinAge(20);
        request.setMaxAge(50);
        request.setIsActive(true);
        request.setMinBalance(new BigDecimal("500.00"));
        request.setCity("台北");
        return request;
    }

    public static UserSearchRequest invalidSearchRequest() {
        UserSearchRequest request = new UserSearchRequest();
        request.setMinAge(60);
        request.setMaxAge(30); // Invalid: min > max
        request.setMinBalance(new BigDecimal("10000.00"));
        request.setMaxBalance(new BigDecimal("1000.00")); // Invalid: min > max
        return request;
    }

    // =============== Test Data Lists ===============

    public static List<Long> sampleUserIds() {
        return List.of(1L, 2L, 3L, 4L, 5L);
    }

    public static List<Long> invalidUserIds() {
        return List.of(-1L, 0L, 999999L);
    }

    public static List<String> validUsernames() {
        return List.of(
                "john_doe",
                "jane_smith",
                "admin_user",
                "test_user_123",
                "developer_01"
        );
    }

    public static List<String> invalidUsernames() {
        return List.of(
                "ab", // Too short
                "user with spaces", // Contains spaces
                "user@with#special", // Invalid characters
                "", // Empty
                "a".repeat(51) // Too long
        );
    }

    public static List<String> validEmails() {
        return List.of(
                "test@example.com",
                "user.name@domain.co.uk",
                "admin+tag@company.org",
                "simple@test.io",
                "long.email.address@very.long.domain.name.com"
        );
    }

    public static List<String> invalidEmails() {
        return List.of(
                "invalid-email",
                "@domain.com",
                "user@",
                "user..double.dot@domain.com",
                "user@domain",
                ""
        );
    }

    // =============== Utility Methods ===============

    /**
     * 生成具有唯一時間戳的用戶名
     */
    public static String uniqueUsername(String prefix) {
        return prefix + "_" + System.currentTimeMillis();
    }

    /**
     * 生成具有唯一時間戳的郵箱
     */
    public static String uniqueEmail(String prefix) {
        return prefix + System.currentTimeMillis() + "@example.com";
    }

    /**
     * 創建批量測試用戶請求
     */
    public static List<UserCreateRequest> batchUserCreateRequests(int count) {
        return java.util.stream.IntStream.range(0, count)
                .mapToObj(i -> {
                    UserCreateRequest request = validUserCreateRequest();
                    request.setUsername("batch_user_" + i + "_" + System.currentTimeMillis());
                    request.setEmail("batch" + i + "_" + System.currentTimeMillis() + "@example.com");
                    request.setFullName("Batch Test User " + i);
                    request.setAge(20 + (i % 50));
                    return request;
                })
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 創建性能測試用戶請求
     */
    public static UserCreateRequest performanceTestUserRequest(int index) {
        UserCreateRequest request = new UserCreateRequest();
        request.setUsername("perf_user_" + String.format("%04d", index));
        request.setEmail("perf" + index + "@test.com");
        request.setFullName("Performance Test User " + index);
        request.setAge(20 + (index % 50));
        request.setIsActive(index % 10 != 0); // 90% active
        request.setBalance(new BigDecimal((1000 + index * 100) + ".00"));
        request.setPhoneNumber("+886-912-345-678");
        request.setCity("台北市");
        request.setCountry("台灣");
        request.setBio("Performance test user #" + index);
        return request;
    }

    /**
     * 創建邊界測試用戶請求
     */
    public static List<UserCreateRequest> boundaryTestUserRequests() {
        return List.of(
                minAgeUserCreateRequest(),
                maxAgeUserCreateRequest(),
                zeroBalanceUserRequest(),
                maxBalanceUserRequest(),
                longUsernameUserRequest(),
                longFullNameUserRequest()
        );
    }

    private static UserCreateRequest zeroBalanceUserRequest() {
        UserCreateRequest request = validUserCreateRequest();
        request.setUsername("zero_balance_" + System.currentTimeMillis());
        request.setBalance(new BigDecimal("0.00"));
        return request;
    }

    private static UserCreateRequest maxBalanceUserRequest() {
        UserCreateRequest request = validUserCreateRequest();
        request.setUsername("max_balance_" + System.currentTimeMillis());
        request.setBalance(new BigDecimal("999999999.99"));
        return request;
    }

    private static UserCreateRequest longUsernameUserRequest() {
        UserCreateRequest request = validUserCreateRequest();
        request.setUsername("very_long_username_for_testing_purposes_max");
        return request;
    }

    private static UserCreateRequest longFullNameUserRequest() {
        UserCreateRequest request = validUserCreateRequest();
        request.setFullName("Very Long Full Name For Testing Maximum Length Validation Purposes");
        return request;
    }
}