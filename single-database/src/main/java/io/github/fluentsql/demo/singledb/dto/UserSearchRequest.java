package io.github.fluentsql.demo.singledb.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSearchRequest {
    private String userName;
    private String emailAddress;
    private Boolean isActive;
    private Integer minAge;
    private Integer maxAge;
}
