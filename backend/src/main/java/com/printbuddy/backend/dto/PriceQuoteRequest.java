package com.printbuddy.backend.dto;

import com.printbuddy.backend.enums.PrintType;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PriceQuoteRequest(

        @NotNull(message = "Document ID is required")
        @Positive(message = "Document ID must be positive")
        Long documentId,

        @NotNull(message = "Shop ID is required")
        @Positive(message = "Shop ID must be positive")
        Long shopId,

        @NotNull(message = "Print type is required")
        PrintType printType,

        @NotNull(message = "Number of copies is required")
        @Min(value = 1, message = "At least one copy is required")
        @Max(value = 20, message = "Maximum 20 copies are allowed")
        Integer copies

) {
}