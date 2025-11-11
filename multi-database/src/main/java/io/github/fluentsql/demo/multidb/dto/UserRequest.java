package io.github.fluentsql.demo.multidb.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for user operations
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRequest {
    private Long userId;
    private String userName;
    private String email;
    private Integer age;
    private Boolean isActive;
}
