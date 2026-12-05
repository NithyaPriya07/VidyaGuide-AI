package com.vidyaguide.service;

import com.vidyaguide.dto.resume.ResumeContentDto;
import com.vidyaguide.entity.Resume;
import com.vidyaguide.exception.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PdfExtractionServiceTest {

    private final ResumePdfService resumePdfService = new ResumePdfService();
    private final PdfExtractionService pdfExtractionService = new PdfExtractionService();

    @Test
    void extractsTextFromGeneratedPdf() {
        Resume resume = new Resume();
        resume.setTitle("Test Java Resume");
        resume.setTemplateName("EXECUTIVE_NAVY");

        ResumeContentDto content = new ResumeContentDto();
        content.setFullName("Ananya Rao");
        content.setEmail("ananya@example.com");
        content.setHeadline("Senior Java Backend Engineer");
        content.setSummary("Experienced with Spring Boot and MySQL microservices.");
        content.setTechnicalSkills(List.of("Java", "Spring Boot", "MySQL", "Docker"));

        byte[] pdfBytes = resumePdfService.generatePdf(resume, content);
        MockMultipartFile file = new MockMultipartFile("file", "ananya_resume.pdf", "application/pdf", pdfBytes);

        String extracted = pdfExtractionService.extractTextFromPdf(file);
        assertTrue(extracted.contains("Ananya Rao"));
        assertTrue(extracted.contains("Spring Boot"));
    }

    @Test
    void rejectsNonPdfFile() {
        MockMultipartFile invalid = new MockMultipartFile("file", "notes.txt", "text/plain", "hello".getBytes());
        assertThrows(ApiException.class, () -> pdfExtractionService.extractTextFromPdf(invalid));
    }
}
