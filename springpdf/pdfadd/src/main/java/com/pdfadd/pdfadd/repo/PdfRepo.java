package com.pdfadd.pdfadd.repo;


import com.pdfadd.pdfadd.entity.PdfEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PdfRepo extends JpaRepository<PdfEntity, Long> {
    Optional<PdfEntity> findById(Long id);
}
