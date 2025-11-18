package com.backend.backend.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VerifyDto {
    private String code;
    private Long userId;
}
