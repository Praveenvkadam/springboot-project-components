package com.pdfadd.pdfadd.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "pdfs")
public class PdfEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, unique = true)
    private String contentUrl;

    @Column(nullable = false, unique = true)
    private String publicId;

    private Long fileSize;

    private String contentType;

    private LocalDateTime uploadedAt = LocalDateTime.now();
}