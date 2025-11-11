package io.github.fluentsql.demo.singledb.controller;

import io.github.fluentsql.demo.singledb.domain.User;
import io.github.fluentsql.demo.singledb.dto.ApiResponse;
import io.github.fluentsql.demo.singledb.dto.CreateUserRequest;
import io.github.fluentsql.demo.singledb.dto.UserSearchRequest;
import io.github.fluentsql.demo.singledb.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public ApiResponse<List<User>> getAllUsers() {
        List<User> users = userService.findAllUsers();
        return ApiResponse.success(users);
    }

    @GetMapping("/{userId}")
    public ApiResponse<User> getUserById(@PathVariable Long userId) {
        User user = userService.findUserById(userId);
        return ApiResponse.success(user);
    }

    @PostMapping("/search")
    public ApiResponse<List<User>> searchUsers(@RequestBody UserSearchRequest request) {
        List<User> users = userService.searchUsers(request);
        return ApiResponse.success(users);
    }

    @PostMapping
    public ApiResponse<String> createUser(@Valid @RequestBody CreateUserRequest request) {
        userService.createUser(request);
        return ApiResponse.success("User created successfully");
    }

    @PutMapping("/{userId}")
    public ApiResponse<String> updateUser(
            @PathVariable Long userId,
            @Valid @RequestBody CreateUserRequest request) {
        userService.updateUser(userId, request);
        return ApiResponse.success("User updated successfully");
    }

    @DeleteMapping("/{userId}")
    public ApiResponse<String> deleteUser(@PathVariable Long userId) {
        userService.deleteUser(userId);
        return ApiResponse.success("User deleted successfully");
    }
}
