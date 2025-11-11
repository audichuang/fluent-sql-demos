package io.github.fluentsql.demo.singledb.repository;

import io.github.audichuang.fluentsql.FluentSql;
import io.github.fluentsql.demo.singledb.domain.User;
import io.github.fluentsql.demo.singledb.dto.UserSearchRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserRepository {

    private final FluentSql fluentSql;

    public List<User> findAll() {
        return fluentSql
                .sqlFile("user/findAllUsers")
                .as(User.class)
                .getList();
    }

    public Optional<User> findById(Long userId) {
        return fluentSql
                .sqlFile("user/findUserById")
                .param("userId", userId)
                .as(User.class)
                .getOne();
    }

    public List<User> findByFilter(UserSearchRequest request) {
        return fluentSql
                .sqlFile("user/findUsersByFilter")
                .param("userName", request.getUserName())
                .param("emailAddress", request.getEmailAddress())
                .param("isActive", request.getIsActive())
                .param("minAge", request.getMinAge())
                .param("maxAge", request.getMaxAge())
                .debug()  // Show dynamic SQL processing
                .as(User.class)
                .getList();
    }

    public void create(String userName, String emailAddress, Integer ageYears, Boolean isActive) {
        fluentSql
                .sqlFile("user/createUser")
                .param("userName", userName)
                .param("emailAddress", emailAddress)
                .param("ageYears", ageYears)
                .param("isActive", isActive)
                .execute();
    }

    public void update(Long userId, String userName, String emailAddress, Integer ageYears, Boolean isActive) {
        fluentSql
                .sqlFile("user/updateUser")
                .param("userId", userId)
                .param("userName", userName)
                .param("emailAddress", emailAddress)
                .param("ageYears", ageYears)
                .param("isActive", isActive)
                .execute();
    }

    public void delete(Long userId) {
        fluentSql
                .sqlFile("user/deleteUser")
                .param("userId", userId)
                .execute();
    }
}
