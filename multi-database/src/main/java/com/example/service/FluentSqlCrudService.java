package com.example.service;

import com.example.dto.request.PageRequest;
import com.example.dto.request.UserCreateRequest;
import com.example.dto.request.UserSearchRequest;
import com.example.dto.request.UserUpdateRequest;
import com.example.dto.response.ApiResponse;
import com.example.dto.response.PageResponse;
import com.example.entity.TestUser;
import io.github.audichuang.fluentsql.FluentSql;
import io.github.audichuang.fluentsql.FluentSql.Query;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FluentSqlCrudService {

    private final FluentSql fluentSql;

    @Transactional(readOnly = true)
    public ApiResponse<List<TestUser>> getAllUsers(PageRequest pageRequest) {
        try {
            log.info("Getting all users with pagination: page={}, size={}", pageRequest.getPage(), pageRequest.getSize());

            List<Map<String, Object>> countResult = fluentSql
                    .from("postgresql-ai")
                    .sqlFile("postgresql/userCount")
                    .debug()
                    .getList();
            long totalCount = ((Number) countResult.get(0).get("count")).longValue();

            List<TestUser> users = fluentSql
                    .from("postgresql-ai")
                    .sqlFile("postgresql/userPagination")
                    .param("sortBy", pageRequest.getSafeSortBy())
                    .param("sortDirection", pageRequest.getNormalizedSortDirection())
                    .param("limit", pageRequest.getSize())
                    .param("offset", pageRequest.getOffset())
                    .debug()
                    .as(TestUser.class)
                    .getList();

            PageResponse<TestUser> pageResponse = PageResponse.of(
                    users,
                    pageRequest.getPage(),
                    pageRequest.getSize(),
                    totalCount,
                    pageRequest.getSafeSortBy(),
                    pageRequest.getNormalizedSortDirection()
            );

            return pageResponse.toApiResponse("用戶列表查詢成功");

        } catch (Exception e) {
            log.error("Error getting all users", e);
            return ApiResponse.error("查詢用戶列表失敗: " + e.getMessage(), "QUERY_ERROR");
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<TestUser> getUserById(Long userId) {
        try {
            log.info("Getting user by id: {}", userId);

            List<TestUser> users = fluentSql
                    .from("postgresql-ai")
                    .sqlFile("postgresql/userById")
                    .param("userId", userId)
                    .debug()
                    .as(TestUser.class)
                    .getList();

            Optional<TestUser> userOpt = users.isEmpty() ? Optional.empty() : Optional.of(users.get(0));

            if (userOpt.isEmpty()) {
                return ApiResponse.notFound("用戶");
            }

            return ApiResponse.success(userOpt.get(), "用戶查詢成功");

        } catch (Exception e) {
            log.error("Error getting user by id: {}", userId, e);
            return ApiResponse.error("查詢用戶失敗: " + e.getMessage(), "QUERY_ERROR");
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<List<TestUser>> searchUsers(UserSearchRequest searchRequest, PageRequest pageRequest) {
        try {
            log.info("Searching users with criteria: {}", searchRequest);

            if (!searchRequest.hasAnySearchCriteria()) {
                return getAllUsers(pageRequest);
            }

            searchRequest.sanitizeInput();
            Map<String, Object> searchParams = searchRequest.toFluentSqlParams();
            Map<String, Object> params = new HashMap<>(searchParams);
            params.put("sortBy", pageRequest.getSafeSortBy());
            params.put("sortDirection", pageRequest.getNormalizedSortDirection());
            params.put("limit", pageRequest.getSize());
            params.put("offset", pageRequest.getOffset());

            Query countQuery = fluentSql
                    .from("postgresql-ai")
                    .sqlFile("postgresql/userSearchCount")
                    .debug();
            for (Map.Entry<String, Object> entry : searchParams.entrySet()) {
                countQuery.param(entry.getKey(), entry.getValue());
            }
            List<Map<String, Object>> countResult = countQuery.getList();
            long totalCount = ((Number) countResult.get(0).get("count")).longValue();

            Query searchQuery = fluentSql
                    .from("postgresql-ai")
                    .sqlFile("postgresql/userDynamicSearch")
                    .debug();
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                searchQuery.param(entry.getKey(), entry.getValue());
            }
            List<TestUser> users = searchQuery.as(TestUser.class).getList();

            PageResponse<TestUser> pageResponse = PageResponse.of(
                    users,
                    pageRequest.getPage(),
                    pageRequest.getSize(),
                    totalCount,
                    pageRequest.getSafeSortBy(),
                    pageRequest.getNormalizedSortDirection()
            );

            return pageResponse.toApiResponse("用戶搜索成功");

        } catch (Exception e) {
            log.error("Error searching users", e);
            return ApiResponse.error("搜索用戶失敗: " + e.getMessage(), "SEARCH_ERROR");
        }
    }

    @Transactional
    public ApiResponse<TestUser> createUser(UserCreateRequest createRequest) {
        try {
            log.info("Creating user: {}", createRequest.getUsername());

            createRequest.sanitizeInput();

            if (existsByUsername(createRequest.getUsername())) {
                return ApiResponse.error("用戶名已存在", "USERNAME_EXISTS");
            }

            if (existsByEmail(createRequest.getEmail())) {
                return ApiResponse.error("郵箱已存在", "EMAIL_EXISTS");
            }

            List<Map<String, Object>> result = fluentSql
                    .from("postgresql-ai")
                    .sqlFile("postgresql/userCreate")
                    .param("username", createRequest.getUsername())
                    .param("email", createRequest.getEmail())
                    .param("fullName", createRequest.getFullName())
                    .param("age", createRequest.getAge())
                    .param("isActive", createRequest.getIsActive())
                    .param("balance", createRequest.getBalance())
                    .param("phoneNumber", createRequest.getPhoneNumber())
                    .param("dateOfBirth", createRequest.getDateOfBirth())
                    .param("city", createRequest.getCity())
                    .param("country", createRequest.getCountry())
                    .param("bio", createRequest.getBio())
                    .param("createdAt", LocalDateTime.now())
                    .param("updatedAt", LocalDateTime.now())
                    .debug()
                    .getList();

            Long newTestUserId = ((Number) result.get(0).get("user_id")).longValue();

            List<TestUser> createdTestUsers = fluentSql
                    .from("postgresql-ai")
                    .sqlFile("postgresql/userById")
                    .param("userId", newTestUserId)
                    .debug()
                    .as(TestUser.class)
                    .getList();
            TestUser createdTestUser = createdTestUsers.get(0);

            return ApiResponse.success(createdTestUser, "用戶創建成功");

        } catch (Exception e) {
            log.error("Error creating user", e);
            return ApiResponse.error("創建用戶失敗: " + e.getMessage(), "CREATE_ERROR");
        }
    }

    @Transactional
    public ApiResponse<TestUser> updateUser(Long userId, UserUpdateRequest updateRequest) {
        try {
            log.info("Updating user: {}", userId);

            if (!updateRequest.hasAnyFieldSet()) {
                return ApiResponse.error("沒有提供要更新的字段", "NO_UPDATE_FIELDS");
            }

            List<TestUser> existingTestUsers = fluentSql
                    .from("postgresql-ai")
                    .sqlFile("postgresql/userById")
                    .param("userId", userId)
                    .debug()
                    .as(TestUser.class)
                    .getList();
            Optional<TestUser> existingTestUserOpt = existingTestUsers.isEmpty() ? Optional.empty() : Optional.of(existingTestUsers.get(0));

            if (existingTestUserOpt.isEmpty()) {
                return ApiResponse.notFound("用戶");
            }

            updateRequest.sanitizeInput();

            if (updateRequest.getUsername() != null &&
                !updateRequest.getUsername().equals(existingTestUserOpt.get().getUsername()) &&
                existsByUsername(updateRequest.getUsername())) {
                return ApiResponse.error("用戶名已存在", "USERNAME_EXISTS");
            }

            if (updateRequest.getEmail() != null &&
                !updateRequest.getEmail().equals(existingTestUserOpt.get().getEmail()) &&
                existsByEmail(updateRequest.getEmail())) {
                return ApiResponse.error("郵箱已存在", "EMAIL_EXISTS");
            }

            fluentSql
                    .from("postgresql-ai")
                    .sqlFile("postgresql/userUpdate")
                    .param("userId", userId)
                    .param("username", updateRequest.getUsername())
                    .param("email", updateRequest.getEmail())
                    .param("fullName", updateRequest.getFullName())
                    .param("age", updateRequest.getAge())
                    .param("isActive", updateRequest.getIsActive())
                    .param("balance", updateRequest.getBalance())
                    .param("phoneNumber", updateRequest.getPhoneNumber())
                    .param("dateOfBirth", updateRequest.getDateOfBirth())
                    .param("city", updateRequest.getCity())
                    .param("country", updateRequest.getCountry())
                    .param("bio", updateRequest.getBio())
                    .param("updatedAt", LocalDateTime.now())
                    .debug()
                    .execute();

            List<TestUser> updatedTestUsers = fluentSql
                    .from("postgresql-ai")
                    .sqlFile("postgresql/userById")
                    .param("userId", userId)
                    .debug()
                    .as(TestUser.class)
                    .getList();
            TestUser updatedTestUser = updatedTestUsers.get(0);

            return ApiResponse.success(updatedTestUser, "用戶更新成功");

        } catch (Exception e) {
            log.error("Error updating user: {}", userId, e);
            return ApiResponse.error("更新用戶失敗: " + e.getMessage(), "UPDATE_ERROR");
        }
    }

    @Transactional
    public ApiResponse<Void> deleteUser(Long userId) {
        try {
            log.info("Deleting user: {}", userId);

            List<TestUser> existingTestUsers = fluentSql
                    .from("postgresql-ai")
                    .sqlFile("postgresql/userById")
                    .param("userId", userId)
                    .debug()
                    .as(TestUser.class)
                    .getList();
            Optional<TestUser> existingTestUserOpt = existingTestUsers.isEmpty() ? Optional.empty() : Optional.of(existingTestUsers.get(0));

            if (existingTestUserOpt.isEmpty()) {
                return ApiResponse.notFound("用戶");
            }

            int rowsAffected = fluentSql
                    .from("postgresql-ai")
                    .sqlFile("postgresql/userDelete")
                    .param("userId", userId)
                    .debug()
                    .execute();

            if (rowsAffected == 0) {
                return ApiResponse.error("刪除用戶失敗", "DELETE_FAILED");
            }

            return ApiResponse.success(null, "用戶刪除成功");

        } catch (Exception e) {
            log.error("Error deleting user: {}", userId, e);
            return ApiResponse.error("刪除用戶失敗: " + e.getMessage(), "DELETE_ERROR");
        }
    }

    @Transactional
    public ApiResponse<Void> batchDeleteUsers(List<Long> userIds) {
        try {
            log.info("Batch deleting users: {}", userIds);

            if (userIds == null || userIds.isEmpty()) {
                return ApiResponse.error("用戶ID列表不能為空", "EMPTY_ID_LIST");
            }

            int totalDeleted = 0;
            for (Long userId : userIds) {
                try {
                    int rowsAffected = fluentSql
                            .from("postgresql-ai")
                            .sqlFile("postgresql/userDelete")
                            .param("userId", userId)
                            .debug()
                            .execute();
                    totalDeleted += rowsAffected;
                } catch (Exception e) {
                    log.warn("Failed to delete user {}: {}", userId, e.getMessage());
                }
            }

            return ApiResponse.success(null, String.format("批量刪除完成，共刪除 %d 個用戶", totalDeleted));

        } catch (Exception e) {
            log.error("Error in batch delete users", e);
            return ApiResponse.error("批量刪除用戶失敗: " + e.getMessage(), "BATCH_DELETE_ERROR");
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<Long> getUserCount() {
        try {
            List<Map<String, Object>> countResult = fluentSql
                    .from("postgresql-ai")
                    .sqlFile("postgresql/userCount")
                    .debug()
                    .getList();
            Long count = ((Number) countResult.get(0).get("count")).longValue();

            return ApiResponse.success(count, "用戶總數查詢成功");

        } catch (Exception e) {
            log.error("Error getting user count", e);
            return ApiResponse.error("查詢用戶總數失敗: " + e.getMessage(), "COUNT_ERROR");
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<Boolean> checkUserExists(Long userId) {
        try {
            List<Map<String, Object>> countResult = fluentSql
                    .from("postgresql-ai")
                    .sqlFile("postgresql/userExistsById")
                    .param("userId", userId)
                    .debug()
                    .getList();
            Long count = ((Number) countResult.get(0).get("count")).longValue();

            boolean exists = count != null && count > 0;
            return ApiResponse.success(exists, "用戶存在檢查完成");

        } catch (Exception e) {
            log.error("Error checking user exists: {}", userId, e);
            return ApiResponse.error("檢查用戶是否存在失敗: " + e.getMessage(), "EXISTS_CHECK_ERROR");
        }
    }

    private boolean existsByUsername(String username) {
        try {
            List<Map<String, Object>> countResult = fluentSql
                    .from("postgresql-ai")
                    .sqlFile("postgresql/userExistsByUsername")
                    .param("username", username)
                    .debug()
                    .getList();
            Long count = ((Number) countResult.get(0).get("count")).longValue();
            return count != null && count > 0;
        } catch (Exception e) {
            log.warn("Error checking username exists: {}", username, e);
            return false;
        }
    }

    private boolean existsByEmail(String email) {
        try {
            List<Map<String, Object>> countResult = fluentSql
                    .from("postgresql-ai")
                    .sqlFile("postgresql/userExistsByEmail")
                    .param("email", email)
                    .debug()
                    .getList();
            Long count = ((Number) countResult.get(0).get("count")).longValue();
            return count != null && count > 0;
        } catch (Exception e) {
            log.warn("Error checking email exists: {}", email, e);
            return false;
        }
    }
}