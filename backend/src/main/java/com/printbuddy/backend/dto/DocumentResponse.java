package com.printbuddy.backend.dto;

import java.time.LocalDateTime;

public record DocumentResponse(

        Long id,

        String originalFileName,

        long fileSize,

        int pageCount,

        LocalDateTime uploadedAt

) {
}