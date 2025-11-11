package com.example;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TestLombok {
    private String name;
    private int age;
}