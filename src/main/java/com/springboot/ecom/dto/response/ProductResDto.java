package com.springboot.ecom.dto.response;

public record ProductResDto(
        String title,
        long id,
        Double price,
        String sellerName
) {
}
