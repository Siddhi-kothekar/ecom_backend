package com.springboot.ecom.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProductReqDto(
        @NotBlank(message = "field cannot be blank")
        String title,
        @NotBlank(message = "field cannot be blank")
        String description,
        @NotNull(message = "Field is mandatory")
        @Min(value = 100)
        Double price

) {
}
