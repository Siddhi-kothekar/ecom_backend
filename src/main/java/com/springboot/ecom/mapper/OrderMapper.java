package com.springboot.ecom.mapper;

import com.springboot.ecom.dto.response.OrderDto;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class OrderMapper {
    public static OrderDto processOrder(OrderDto orderDto) {
        return new OrderDto(
                orderDto.productId(),
                orderDto.productTitle(),
                orderDto.actualPrice(),
                orderDto.discount(),
                orderDto.quantity(),
                orderDto.dateOdPurchase(),
                orderDto.sellerName(),
                orderDto.paidPrice(),
                orderDto.rating() != 0 || orderDto.reviewText() != null,
                orderDto.rating(),
                orderDto.reviewText(),
                Instant.now().minus(4, ChronoUnit.DAYS).isBefore(orderDto.deliveredDate()),
                orderDto.deliveredDate()
        );
    }
}
