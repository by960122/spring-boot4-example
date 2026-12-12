package com.example.model;

import java.util.List;

import lombok.Data;

/**
 * @author: BYDylan
 * @date: 2026-12-12 21:31:25
 * @description:
 */
@Data
public class People {
    private Long id;
    private String username;
    private int age;
    private List<String> roles;
}
