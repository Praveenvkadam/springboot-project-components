package com.pdfadd.pdfadd.service;

import com.pdfadd.pdfadd.DTO.PdfRes;
import com.pdfadd.pdfadd.entity.PdfEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface pdfService {
    PdfEntity upload(MultipartFile file, String title);
    PdfRes toResponse(PdfEntity entity);
    void delete(Long id);
    PdfEntity getById(Long id);
}
