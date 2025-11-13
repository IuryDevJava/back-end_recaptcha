package com.iurydev.recaptcha.dto;

import lombok.Data;

@Data
public class CreateUserRequest {
    private String name;
    private String phone;
}
