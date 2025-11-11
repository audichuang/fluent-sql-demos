package io.github.fluentsql.demo.singledb.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserRequest {

    @NotBlank(message = "User name is required")
    private String userName;

    @Email(message = "Invalid email format")
    private String emailAddress;

    @Min(value = 0, message = "Age must be positive")
    private Integer ageYears;

    private Boolean isActive;
}
