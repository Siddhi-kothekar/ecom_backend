package com.springboot.ecom.dto.response;

import java.time.Instant;

public record OrderDto(
        long productId,
        String productTitle,
        double actualPrice,
        double discount,
        int quantity,
        Instant dateOdPurchase,
        String sellerName,
        double paidPrice,
        boolean isReviewGiven,
        int rating,
        String reviewText,
        boolean isReturnedAllowed,
        Instant deliveredDate
) {
}
