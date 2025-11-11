package io.github.fluentsql.demo.singledb.service;

import io.github.fluentsql.demo.singledb.domain.User;
import io.github.fluentsql.demo.singledb.dto.CreateUserRequest;
import io.github.fluentsql.demo.singledb.dto.UserSearchRequest;
import io.github.fluentsql.demo.singledb.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
    }

    @Transactional(readOnly = true)
    public List<User> searchUsers(UserSearchRequest request) {
        return userRepository.findByFilter(request);
    }

    @Transactional
    public void createUser(CreateUserRequest request) {
        userRepository.create(
                request.getUserName(),
                request.getEmailAddress(),
                request.getAgeYears(),
                request.getIsActive()
        );
    }

    @Transactional
    public void updateUser(Long userId, CreateUserRequest request) {
        // Check if user exists
        userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        userRepository.update(
                userId,
                request.getUserName(),
                request.getEmailAddress(),
                request.getAgeYears(),
                request.getIsActive()
        );
    }

    @Transactional
    public void deleteUser(Long userId) {
        // Check if user exists
        userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        userRepository.delete(userId);
    }
}
