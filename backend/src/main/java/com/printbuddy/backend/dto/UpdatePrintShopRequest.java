package com.printbuddy.backend.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record UpdatePrintShopRequest(

        @NotBlank(message = "Shop name is required")
        @Size(max = 100)
        String shopName,

        @NotBlank(message = "Address is required")
        @Size(max = 255)
        String address,

        @NotBlank(message = "Phone number is required")
        @Size(max = 20)
        String phoneNumber,

        @NotNull(message = "Black and white price is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than zero")
        @Digits(integer = 8, fraction = 2)
        BigDecimal blackWhitePrice,

        @NotNull(message = "Color price is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than zero")
        @Digits(integer = 8, fraction = 2)
        BigDecimal colorPrice,

        @NotNull(message = "Shop status is required")
        Boolean active

) {
}