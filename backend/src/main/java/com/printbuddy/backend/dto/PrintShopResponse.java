package com.printbuddy.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PrintShopResponse(

        Long id,

        String shopName,

        String address,

        String phoneNumber,

        BigDecimal blackWhitePrice,

        BigDecimal colorPrice,

        boolean active,

        LocalDateTime createdAt

) {
}