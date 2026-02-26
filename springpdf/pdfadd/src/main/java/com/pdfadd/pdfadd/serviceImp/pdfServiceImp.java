package com.pdfadd.pdfadd.serviceImp;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.pdfadd.pdfadd.DTO.PdfRes;
import com.pdfadd.pdfadd.entity.PdfEntity;
import com.pdfadd.pdfadd.repo.PdfRepo;
import com.pdfadd.pdfadd.service.pdfService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
public class pdfServiceImp implements pdfService {

    private final PdfRepo pdfRepository;
    private final Cloudinary cloudinary;

    public pdfServiceImp(PdfRepo pdfRepository, Cloudinary cloudinary) {
        this.pdfRepository = pdfRepository;
        this.cloudinary = cloudinary;
    }

    @Override
    public PdfEntity upload(MultipartFile file, String title) {
        validateFile(file);
        try {
            String publicId = "pdfs/" + UUID.randomUUID();

            Map uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "resource_type", "raw",   // ✅ raw for PDFs
                            "public_id", publicId
                    )
            );

            String cloudName = cloudinary.config.cloudName;
            String version = uploadResult.get("version").toString();
            String returnedPublicId = uploadResult.get("public_id").toString();

            // ✅ Correct delivery URL for raw resources
            String deliveryUrl = "https://res.cloudinary.com/" + cloudName
                    + "/raw/upload/v" + version
                    + "/" + returnedPublicId;

            PdfEntity entity = new PdfEntity();
            entity.setTitle(title);
            entity.setContentUrl(deliveryUrl);
            entity.setPublicId(returnedPublicId);
            entity.setFileSize(((Number) uploadResult.get("bytes")).longValue());
            entity.setContentType("application/pdf");
            entity.setUploadedAt(LocalDateTime.now());

            return pdfRepository.save(entity);

        } catch (Exception e) {
            throw new RuntimeException("PDF upload failed: " + e.getMessage(), e);
        }
    }

    @Override
    public PdfRes toResponse(PdfEntity entity) {
        return new PdfRes(
                entity.getId(),
                entity.getTitle(),
                entity.getContentUrl(),
                entity.getUploadedAt()
        );
    }

    @Override
    public void delete(Long id) {
        PdfEntity entity = pdfRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("PDF not found with id: " + id));
        try {
            // ✅ Delete from Cloudinary
            cloudinary.uploader().destroy(
                    entity.getPublicId(),
                    ObjectUtils.asMap("resource_type", "raw")
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete from Cloudinary: " + e.getMessage(), e);
        }
        pdfRepository.deleteById(id);
    }

    @Override
    public PdfEntity getById(Long id) {
        return pdfRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("PDF not found with id: " + id));
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty())
            throw new IllegalArgumentException("Empty file");
        if (!"application/pdf".equals(file.getContentType()))
            throw new IllegalArgumentException("Only PDF files are allowed");
        if (file.getSize() > 5 * 1024 * 1024)
            throw new IllegalArgumentException("File size must not exceed 5MB");
    }
}