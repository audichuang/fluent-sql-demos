package io.github.fluentsql.demo.multidb.controller;

import io.github.fluentsql.demo.multidb.domain.User;
import io.github.fluentsql.demo.multidb.dto.ApiResponse;
import io.github.fluentsql.demo.multidb.dto.UserRequest;
import io.github.fluentsql.demo.multidb.service.PostgreSqlService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * PostgreSQL Controller
 *
 * Demonstrates CRUD operations on PostgreSQL database
 */
@RestController
@RequestMapping("/api/postgresql/users")
@RequiredArgsConstructor
@Slf4j
public class PostgreSqlController {

    private final PostgreSqlService postgreSqlService;

    @GetMapping
    public ApiResponse<List<User>> getAllUsers() {
        log.info("GET /api/postgresql/users - Get all users");
        List<User> users = postgreSqlService.getAllUsers();
        return ApiResponse.success(users);
    }

    @GetMapping("/{userId}")
    public ApiResponse<User> getUserById(@PathVariable Long userId) {
        log.info("GET /api/postgresql/users/{} - Get user by ID", userId);
        User user = postgreSqlService.getUserById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        return ApiResponse.success(user);
    }

    @PostMapping
    public ApiResponse<String> createUser(@RequestBody UserRequest request) {
        log.info("POST /api/postgresql/users - Create user: {}", request.getUserName());
        postgreSqlService.createUser(request);
        return ApiResponse.success("User created successfully");
    }

    @PutMapping("/{userId}")
    public ApiResponse<String> updateUser(@PathVariable Long userId, @RequestBody UserRequest request) {
        log.info("PUT /api/postgresql/users/{} - Update user", userId);
        postgreSqlService.updateUser(userId, request);
        return ApiResponse.success("User updated successfully");
    }

    @DeleteMapping("/{userId}")
    public ApiResponse<String> deleteUser(@PathVariable Long userId) {
        log.info("DELETE /api/postgresql/users/{} - Delete user", userId);
        postgreSqlService.deleteUser(userId);
        return ApiResponse.success("User deleted successfully");
    }
}
