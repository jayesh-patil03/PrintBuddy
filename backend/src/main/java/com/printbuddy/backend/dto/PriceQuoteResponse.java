package com.printbuddy.backend.dto;

import com.printbuddy.backend.enums.PrintType;

import java.math.BigDecimal;

public record PriceQuoteResponse(

        Long documentId,

        Long shopId,

        PrintType printType,

        int pageCount,

        int copies,

        int totalPrintedPages,

        BigDecimal pricePerPage,

        BigDecimal totalPrice

) {
}