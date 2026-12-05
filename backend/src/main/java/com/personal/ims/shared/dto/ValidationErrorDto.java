package com.personal.ims.shared.dto;

import jakarta.validation.constraints.NotBlank;

public record ValidationErrorDto(
                String field,
                String code,
                String message) {

}
