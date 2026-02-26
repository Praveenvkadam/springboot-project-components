package com.pdfadd.pdfadd.controller;

import com.pdfadd.pdfadd.DTO.PdfRes;
import com.pdfadd.pdfadd.entity.PdfEntity;
import com.pdfadd.pdfadd.service.pdfService;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URL;

@RestController
@RequestMapping("/pdf")
public class PdfController {

    private final pdfService pdfService;

    public PdfController(pdfService pdfService) {
        this.pdfService = pdfService;
    }

    // ✅ Upload PDF
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PdfRes upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title
    ) {
        PdfEntity saved = pdfService.upload(file, title);
        return pdfService.toResponse(saved);
    }

    // ✅ Read text from uploaded file (PDFBox 3.x fix)
    @PostMapping(value = "/read", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> readUploadedPdf(
            @RequestParam("file") MultipartFile file
    ) {
        try {
            PDDocument document = PDDocument.load(file.getBytes());
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            document.close();
            return ResponseEntity.ok(text);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Failed to read PDF: " + e.getMessage());
        }
    }

    // ✅ Read text from Cloudinary URL by ID (PDFBox 3.x fix)
    @GetMapping("/read/{id}")
    public ResponseEntity<String> readPdfById(@PathVariable Long id) {
        try {
            PdfEntity entity = pdfService.getById(id);
            URL url = new URL(entity.getContentUrl());
            byte[] pdfBytes = url.openStream().readAllBytes(); // ✅ fix
            PDDocument document = PDDocument.load(pdfBytes);
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            document.close();
            return ResponseEntity.ok(text);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Failed to read PDF: " + e.getMessage());
        }
    }

    @GetMapping("/view/{id}")
    public ResponseEntity<byte[]> viewPdf(@PathVariable Long id) {
        try {
            PdfEntity entity = pdfService.getById(id);
            URL url = new URL(entity.getContentUrl());
            byte[] pdfBytes = url.openStream().readAllBytes();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline");  // ✅ forces view not download

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }
}