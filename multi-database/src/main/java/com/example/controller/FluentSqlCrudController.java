package com.example.controller;

import com.example.dto.request.PageRequest;
import com.example.dto.request.UserCreateRequest;
import com.example.dto.request.UserSearchRequest;
import com.example.dto.request.UserUpdateRequest;
import com.example.dto.response.ApiResponse;
import com.example.entity.TestUser;
import com.example.service.FluentSqlCrudService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/fluent/users")
@RequiredArgsConstructor
@Tag(name = "FluentSQL TestUser Management", description = "Complete CRUD operations for users using FluentSQL framework")
public class FluentSqlCrudController {

    private final FluentSqlCrudService crudService;

    @GetMapping
    @Operation(
        summary = "Get all users with pagination",
        description = "Retrieve a paginated list of all users with sorting options"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "TestUsers retrieved successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid pagination parameters"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "500",
            description = "Internal server error"
        )
    })
    public ResponseEntity<ApiResponse<List<TestUser>>> getAllUsers(
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(defaultValue = "0") Integer page,

            @Parameter(description = "Page size", example = "20")
            @RequestParam(defaultValue = "20") Integer size,

            @Parameter(description = "Sort field", example = "user_id")
            @RequestParam(defaultValue = "user_id") String sortBy,

            @Parameter(description = "Sort direction", example = "DESC")
            @RequestParam(defaultValue = "DESC") String sortDirection
    ) {
        try {
            PageRequest pageRequest = PageRequest.of(page, size, sortBy, sortDirection);

            if (!pageRequest.isValid()) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("無效的分頁參數", "INVALID_PAGINATION"));
            }

            ApiResponse<List<TestUser>> response = crudService.getAllUsers(pageRequest);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error in getAllUsers", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.internalError());
        }
    }

    @GetMapping("/{userId}")
    @Operation(
        summary = "Get user by ID",
        description = "Retrieve a specific user by their ID"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "TestUser found",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "TestUser not found"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid user ID"
        )
    })
    public ResponseEntity<ApiResponse<TestUser>> getTestUserById(
            @Parameter(description = "TestUser ID", example = "1", required = true)
            @PathVariable Long userId
    ) {
        try {
            if (userId == null || userId <= 0) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("無效的用戶ID", "INVALID_USER_ID"));
            }

            ApiResponse<TestUser> response = crudService.getUserById(userId);

            if (!response.getSuccess()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error in getTestUserById: {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.internalError());
        }
    }

    @PostMapping("/search")
    @Operation(
        summary = "Search users with criteria",
        description = "Search users using various criteria with pagination support"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Search completed successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid search criteria"
        )
    })
    public ResponseEntity<ApiResponse<List<TestUser>>> searchTestUsers(
            @RequestBody @Valid UserSearchRequest searchRequest,
            BindingResult bindingResult,

            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(defaultValue = "0") Integer page,

            @Parameter(description = "Page size", example = "20")
            @RequestParam(defaultValue = "20") Integer size,

            @Parameter(description = "Sort field", example = "user_id")
            @RequestParam(defaultValue = "user_id") String sortBy,

            @Parameter(description = "Sort direction", example = "DESC")
            @RequestParam(defaultValue = "DESC") String sortDirection
    ) {
        try {
            if (bindingResult.hasErrors()) {
                List<String> errors = bindingResult.getFieldErrors().stream()
                    .map(error -> error.getField() + ": " + error.getDefaultMessage())
                    .collect(Collectors.toList());
                return ResponseEntity.badRequest()
                    .body(ApiResponse.validationError(errors));
            }

            PageRequest pageRequest = PageRequest.of(page, size, sortBy, sortDirection);

            if (!pageRequest.isValid()) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("無效的分頁參數", "INVALID_PAGINATION"));
            }

            ApiResponse<List<TestUser>> response = crudService.searchUsers(searchRequest, pageRequest);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error in searchTestUsers", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.internalError());
        }
    }

    @PostMapping
    @Operation(
        summary = "Create new user",
        description = "Create a new user with the provided information"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "TestUser created successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid user data or validation errors"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "409",
            description = "TestUsername or email already exists"
        )
    })
    public ResponseEntity<ApiResponse<TestUser>> createTestUser(
            @RequestBody @Valid UserCreateRequest createRequest,
            BindingResult bindingResult
    ) {
        try {
            if (bindingResult.hasErrors()) {
                List<String> errors = bindingResult.getFieldErrors().stream()
                    .map(error -> error.getField() + ": " + error.getDefaultMessage())
                    .collect(Collectors.toList());
                return ResponseEntity.badRequest()
                    .body(ApiResponse.validationError(errors));
            }

            if (!createRequest.isValidInput()) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("用戶輸入驗證失敗", "INVALID_INPUT"));
            }

            ApiResponse<TestUser> response = crudService.createUser(createRequest);

            if (!response.getSuccess()) {
                if ("USERNAME_EXISTS".equals(response.getErrorCode()) ||
                    "EMAIL_EXISTS".equals(response.getErrorCode())) {
                    return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
                }
                return ResponseEntity.badRequest().body(response);
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            log.error("Error in createTestUser", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.internalError());
        }
    }

    @PutMapping("/{userId}")
    @Operation(
        summary = "Update user",
        description = "Update an existing user with the provided information"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "TestUser updated successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid user data or validation errors"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "TestUser not found"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "409",
            description = "TestUsername or email already exists"
        )
    })
    public ResponseEntity<ApiResponse<TestUser>> updateTestUser(
            @Parameter(description = "TestUser ID", example = "1", required = true)
            @PathVariable Long userId,

            @RequestBody @Valid UserUpdateRequest updateRequest,
            BindingResult bindingResult
    ) {
        try {
            if (userId == null || userId <= 0) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("無效的用戶ID", "INVALID_USER_ID"));
            }

            if (bindingResult.hasErrors()) {
                List<String> errors = bindingResult.getFieldErrors().stream()
                    .map(error -> error.getField() + ": " + error.getDefaultMessage())
                    .collect(Collectors.toList());
                return ResponseEntity.badRequest()
                    .body(ApiResponse.validationError(errors));
            }

            ApiResponse<TestUser> response = crudService.updateUser(userId, updateRequest);

            if (!response.getSuccess()) {
                if ("NOT_FOUND".equals(response.getErrorCode())) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                }
                if ("USERNAME_EXISTS".equals(response.getErrorCode()) ||
                    "EMAIL_EXISTS".equals(response.getErrorCode())) {
                    return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
                }
                return ResponseEntity.badRequest().body(response);
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error in updateTestUser: {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.internalError());
        }
    }

    @DeleteMapping("/{userId}")
    @Operation(
        summary = "Delete user",
        description = "Delete a user by their ID"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "TestUser deleted successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "TestUser not found"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid user ID"
        )
    })
    public ResponseEntity<ApiResponse<Void>> deleteTestUser(
            @Parameter(description = "TestUser ID", example = "1", required = true)
            @PathVariable Long userId
    ) {
        try {
            if (userId == null || userId <= 0) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("無效的用戶ID", "INVALID_USER_ID"));
            }

            ApiResponse<Void> response = crudService.deleteUser(userId);

            if (!response.getSuccess()) {
                if ("NOT_FOUND".equals(response.getErrorCode())) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                }
                return ResponseEntity.badRequest().body(response);
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error in deleteTestUser: {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.internalError());
        }
    }

    @DeleteMapping("/batch")
    @Operation(
        summary = "Batch delete users",
        description = "Delete multiple users by their IDs"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Batch delete completed"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid user ID list"
        )
    })
    public ResponseEntity<ApiResponse<Void>> batchDeleteTestUsers(
            @Parameter(description = "List of user IDs to delete", required = true)
            @RequestBody List<Long> userIds
    ) {
        try {
            if (userIds == null || userIds.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("用戶ID列表不能為空", "EMPTY_ID_LIST"));
            }

            // Validate all IDs
            for (Long userId : userIds) {
                if (userId == null || userId <= 0) {
                    return ResponseEntity.badRequest()
                        .body(ApiResponse.error("包含無效的用戶ID", "INVALID_USER_ID"));
                }
            }

            ApiResponse<Void> response = crudService.batchDeleteUsers(userIds);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error in batchDeleteTestUsers", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.internalError());
        }
    }

    @GetMapping("/count")
    @Operation(
        summary = "Get user count",
        description = "Get the total number of users in the system"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "TestUser count retrieved successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<Long>> getTestUserCount() {
        try {
            ApiResponse<Long> response = crudService.getUserCount();
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error in getTestUserCount", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.internalError());
        }
    }

    @GetMapping("/{userId}/exists")
    @Operation(
        summary = "Check if user exists",
        description = "Check if a user exists by their ID"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "TestUser existence check completed",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid user ID"
        )
    })
    public ResponseEntity<ApiResponse<Boolean>> checkTestUserExists(
            @Parameter(description = "TestUser ID", example = "1", required = true)
            @PathVariable Long userId
    ) {
        try {
            if (userId == null || userId <= 0) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("無效的用戶ID", "INVALID_USER_ID"));
            }

            ApiResponse<Boolean> response = crudService.checkUserExists(userId);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error in checkTestUserExists: {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.internalError());
        }
    }
}