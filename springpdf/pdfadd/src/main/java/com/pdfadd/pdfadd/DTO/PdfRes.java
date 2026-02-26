package com.pdfadd.pdfadd.DTO;

import java.time.LocalDateTime;

public record PdfRes(
        Long id,
        String title,
        String contentUrl,
        LocalDateTime uploadedAt
) {
}
