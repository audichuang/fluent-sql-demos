package com.example.controller;

import com.example.dto.request.ModeTestRequest;
import com.example.dto.response.ModeTestResponse;
import com.example.entity.TestUser;
import com.example.service.FluentSqlModeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * FluentSQL 模式測試控制器
 * 提供 API 端點測試不同模式下的 CRUD 操作行為
 */
@Slf4j
@RestController
@RequestMapping("/api/fluent/test")
@RequiredArgsConstructor
@Tag(name = "FluentSQL Mode Testing", description = "FluentSQL 不同模式測試 API")
public class FluentSqlModeTestController {

    private final FluentSqlModeService modeService;

    // === CREATE 操作測試 ===

    @PostMapping("/mode/create")
    @Operation(
        summary = "測試 CREATE 操作",
        description = "測試不同模式下的新增操作行為，包括參數處理和 SQL 生成"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "CREATE 測試完成",
            content = @Content(schema = @Schema(implementation = ModeTestResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "測試請求參數錯誤"
        )
    })
    public ResponseEntity<ModeTestResponse<TestUser>> testCreateOperation(
            @RequestBody @Valid ModeTestRequest request,
            BindingResult bindingResult
    ) {
        try {
            if (bindingResult.hasErrors()) {
                return handleValidationErrors(bindingResult, request.getMode());
            }

            if (!request.isValid()) {
                return ResponseEntity.badRequest()
                    .body(ModeTestResponse.error(request.getMode(), "無效的測試模式", "INVALID_MODE"));
            }

            ModeTestResponse<TestUser> response = modeService.testCreateOperation(request);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("CREATE 操作測試失敗", e);
            return ResponseEntity.internalServerError()
                .body(ModeTestResponse.error(request.getMode(), "內部錯誤: " + e.getMessage(), "INTERNAL_ERROR"));
        }
    }

    // === READ 操作測試 ===

    @PostMapping("/mode/read")
    @Operation(
        summary = "測試 READ 操作",
        description = "測試不同模式下的查詢操作，重點驗證動態條件處理差異"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "READ 測試完成",
            content = @Content(schema = @Schema(implementation = ModeTestResponse.class))
        )
    })
    public ResponseEntity<ModeTestResponse<List<TestUser>>> testReadOperation(
            @RequestBody @Valid ModeTestRequest request,
            BindingResult bindingResult
    ) {
        try {
            if (bindingResult.hasErrors()) {
                return handleValidationErrors(bindingResult, request.getMode());
            }

            if (!request.isValid()) {
                return ResponseEntity.badRequest()
                    .body(ModeTestResponse.error(request.getMode(), "無效的測試模式", "INVALID_MODE"));
            }

            ModeTestResponse<List<TestUser>> response = modeService.testReadOperation(request);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("READ 操作測試失敗", e);
            return ResponseEntity.internalServerError()
                .body(ModeTestResponse.error(request.getMode(), "內部錯誤: " + e.getMessage(), "INTERNAL_ERROR"));
        }
    }

    // === UPDATE 操作測試 ===

    @PutMapping("/mode/update")
    @Operation(
        summary = "測試 UPDATE 操作",
        description = "測試不同模式下的更新操作，包括動態 SET 和 WHERE 條件處理"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "UPDATE 測試完成",
            content = @Content(schema = @Schema(implementation = ModeTestResponse.class))
        )
    })
    public ResponseEntity<ModeTestResponse<Integer>> testUpdateOperation(
            @RequestBody @Valid ModeTestRequest request,
            BindingResult bindingResult
    ) {
        try {
            if (bindingResult.hasErrors()) {
                return handleValidationErrors(bindingResult, request.getMode());
            }

            if (!request.isValid()) {
                return ResponseEntity.badRequest()
                    .body(ModeTestResponse.error(request.getMode(), "無效的測試模式", "INVALID_MODE"));
            }

            ModeTestResponse<Integer> response = modeService.testUpdateOperation(request);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("UPDATE 操作測試失敗", e);
            return ResponseEntity.internalServerError()
                .body(ModeTestResponse.error(request.getMode(), "內部錯誤: " + e.getMessage(), "INTERNAL_ERROR"));
        }
    }

    // === DELETE 操作測試 ===

    @DeleteMapping("/mode/delete")
    @Operation(
        summary = "測試 DELETE 操作",
        description = "測試不同模式下的刪除操作，驗證安全性和條件處理"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "DELETE 測試完成",
            content = @Content(schema = @Schema(implementation = ModeTestResponse.class))
        )
    })
    public ResponseEntity<ModeTestResponse<Integer>> testDeleteOperation(
            @RequestBody @Valid ModeTestRequest request,
            BindingResult bindingResult
    ) {
        try {
            if (bindingResult.hasErrors()) {
                return handleValidationErrors(bindingResult, request.getMode());
            }

            if (!request.isValid()) {
                return ResponseEntity.badRequest()
                    .body(ModeTestResponse.error(request.getMode(), "無效的測試模式", "INVALID_MODE"));
            }

            ModeTestResponse<Integer> response = modeService.testDeleteOperation(request);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("DELETE 操作測試失敗", e);
            return ResponseEntity.internalServerError()
                .body(ModeTestResponse.error(request.getMode(), "內部錯誤: " + e.getMessage(), "INTERNAL_ERROR"));
        }
    }

    // === COUNT 操作測試 ===

    @PostMapping("/mode/count")
    @Operation(
        summary = "測試 COUNT 操作",
        description = "測試不同模式下的計數操作，驗證 COUNT SQL 轉換和條件處理"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "COUNT 測試完成",
            content = @Content(schema = @Schema(implementation = ModeTestResponse.class))
        )
    })
    public ResponseEntity<ModeTestResponse<Long>> testCountOperation(
            @RequestBody @Valid ModeTestRequest request,
            BindingResult bindingResult
    ) {
        try {
            if (bindingResult.hasErrors()) {
                return handleValidationErrors(bindingResult, request.getMode());
            }

            if (!request.isValid()) {
                return ResponseEntity.badRequest()
                    .body(ModeTestResponse.error(request.getMode(), "無效的測試模式", "INVALID_MODE"));
            }

            ModeTestResponse<Long> response = modeService.testCountOperation(request);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("COUNT 操作測試失敗", e);
            return ResponseEntity.internalServerError()
                .body(ModeTestResponse.error(request.getMode(), "內部錯誤: " + e.getMessage(), "INTERNAL_ERROR"));
        }
    }

    // === 模式比較測試 ===

    @PostMapping("/mode/compare")
    @Operation(
        summary = "比較不同模式處理結果",
        description = "同時執行預設、增強、舊版三種模式，比較處理結果差異"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "模式比較完成",
            content = @Content(schema = @Schema(implementation = ModeTestResponse.class))
        )
    })
    public ResponseEntity<ModeTestResponse<Map<String, Object>>> compareModes(
            @RequestBody @Valid ModeTestRequest request,
            BindingResult bindingResult
    ) {
        try {
            if (bindingResult.hasErrors()) {
                return handleValidationErrors(bindingResult, "COMPARISON");
            }

            ModeTestResponse<Map<String, Object>> response = modeService.compareModes(request);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("模式比較測試失敗", e);
            return ResponseEntity.internalServerError()
                .body(ModeTestResponse.error("COMPARISON", "內部錯誤: " + e.getMessage(), "INTERNAL_ERROR"));
        }
    }

    // === 參數遮罩測試 ===

    @PostMapping("/security/masking")
    @Operation(
        summary = "測試參數遮罩功能",
        description = "測試敏感參數的遮罩處理功能"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "參數遮罩測試完成",
            content = @Content(schema = @Schema(implementation = ModeTestResponse.class))
        )
    })
    public ResponseEntity<ModeTestResponse<Map<String, Object>>> testParameterMasking(
            @RequestBody Map<String, Object> parameters
    ) {
        try {
            if (parameters == null || parameters.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(ModeTestResponse.error("MASKING_TEST", "參數不能為空", "EMPTY_PARAMETERS"));
            }

            ModeTestResponse<Map<String, Object>> response = modeService.testParameterMasking(parameters);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("參數遮罩測試失敗", e);
            return ResponseEntity.internalServerError()
                .body(ModeTestResponse.error("MASKING_TEST", "內部錯誤: " + e.getMessage(), "INTERNAL_ERROR"));
        }
    }

    // === 快速測試端點 ===

    @GetMapping("/mode/{mode}/quick")
    @Operation(
        summary = "快速模式測試",
        description = "使用預設參數快速測試指定模式的基本功能"
    )
    public ResponseEntity<ModeTestResponse<List<TestUser>>> quickModeTest(
            @Parameter(description = "測試模式", example = "ENHANCED", required = true)
            @PathVariable String mode,

            @Parameter(description = "包含空參數", example = "true")
            @RequestParam(defaultValue = "false") Boolean includeEmpty,

            @Parameter(description = "包含 null 參數", example = "true")
            @RequestParam(defaultValue = "false") Boolean includeNull
    ) {
        try {
            if (!isValidMode(mode)) {
                return ResponseEntity.badRequest()
                    .body(ModeTestResponse.error(mode, "無效的測試模式", "INVALID_MODE"));
            }

            ModeTestRequest request = createQuickTestRequest(mode, includeEmpty, includeNull);
            ModeTestResponse<List<TestUser>> response = modeService.testReadOperation(request);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("快速模式測試失敗", e);
            return ResponseEntity.internalServerError()
                .body(ModeTestResponse.error(mode, "內部錯誤: " + e.getMessage(), "INTERNAL_ERROR"));
        }
    }

    @GetMapping("/health")
    @Operation(
        summary = "測試健康檢查",
        description = "檢查測試 API 的健康狀態"
    )
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", System.currentTimeMillis());
        health.put("service", "FluentSQL Mode Test");
        health.put("availableModes", List.of("DEFAULT", "ENHANCED", "LEGACY"));
        health.put("supportedOperations", List.of("CREATE", "READ", "UPDATE", "DELETE", "COUNT"));
        return ResponseEntity.ok(health);
    }

    // === 輔助方法 ===

    private <T> ResponseEntity<ModeTestResponse<T>> handleValidationErrors(BindingResult bindingResult, String mode) {
        List<String> errors = bindingResult.getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.toList());

        String errorMessage = "驗證失敗: " + String.join(", ", errors);
        return ResponseEntity.badRequest()
                .body(ModeTestResponse.error(mode, errorMessage, "VALIDATION_ERROR"));
    }

    private boolean isValidMode(String mode) {
        return "DEFAULT".equalsIgnoreCase(mode) ||
               "ENHANCED".equalsIgnoreCase(mode) ||
               "LEGACY".equalsIgnoreCase(mode);
    }

    private ModeTestRequest createQuickTestRequest(String mode, Boolean includeEmpty, Boolean includeNull) {
        var request = ModeTestRequest.builder()
                .mode(mode.toUpperCase())
                .page(0)
                .size(20)
                .build();

        if (includeEmpty) {
            request.setUsername("");
            request.setEmail("");
            request.setNameLike("");
        }

        if (includeNull) {
            request.setMinAge(null);
            request.setMaxAge(null);
            request.setIsActive(null);
            request.setStartDate(null);
            request.setEndDate(null);
        } else {
            request.setMinAge(18);
            request.setMaxAge(65);
            request.setIsActive(true);
        }

        return request;
    }
}