package com.vidyaguide.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.draw.LineSeparator;
import com.vidyaguide.dto.resume.ResumeContentDto;
import com.vidyaguide.entity.Resume;
import com.vidyaguide.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.stream.Collectors;

@Service
public class ResumePdfService {

    public byte[] generatePdf(Resume resume, ResumeContentDto content) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 36, 36, 34, 34);
            PdfWriter.getInstance(document, baos);
            document.open();

            String template = resume.getTemplateName() != null ? resume.getTemplateName() : "EXECUTIVE_NAVY";
            Color accentColor = switch (template) {
                case "MODERN_INDIGO" -> new Color(79, 70, 229);
                case "CLASSIC_ATS" -> new Color(17, 24, 39);
                default -> new Color(11, 23, 57);
            };

            Font nameFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 19,
                    "EXECUTIVE_NAVY".equals(template) ? Color.WHITE : accentColor);
            Font headlineFont = FontFactory.getFont(FontFactory.HELVETICA, 10.5f,
                    "EXECUTIVE_NAVY".equals(template) ? new Color(219, 234, 254) : new Color(55, 65, 81));
            Font contactFont = FontFactory.getFont(FontFactory.HELVETICA, 9,
                    "EXECUTIVE_NAVY".equals(template) ? new Color(226, 232, 240) : new Color(75, 85, 99));

            Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11.5f, accentColor);
            Font itemTitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, new Color(15, 23, 42));
            Font itemSubFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9.5f, new Color(51, 65, 85));
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 9.5f, new Color(30, 41, 59));

            String contactLine = joinNonBlank("  |  ",
                    content.getEmail(),
                    content.getPhone(),
                    content.getLocation(),
                    content.getLinkedinUrl(),
                    content.getGithubUrl());

            if ("EXECUTIVE_NAVY".equals(template)) {
                PdfPTable headerTable = new PdfPTable(1);
                headerTable.setWidthPercentage(100);
                PdfPCell cell = new PdfPCell();
                cell.setBackgroundColor(accentColor);
                cell.setPadding(14);
                cell.setBorder(Rectangle.NO_BORDER);

                Paragraph nameP = new Paragraph(safe(content.getFullName()), nameFont);
                cell.addElement(nameP);
                if (hasText(content.getHeadline())) {
                    Paragraph headP = new Paragraph(content.getHeadline(), headlineFont);
                    headP.setSpacingBefore(2);
                    cell.addElement(headP);
                }
                if (hasText(contactLine)) {
                    Paragraph contP = new Paragraph(contactLine, contactFont);
                    contP.setSpacingBefore(5);
                    cell.addElement(contP);
                }
                headerTable.addCell(cell);
                headerTable.setSpacingAfter(10);
                document.add(headerTable);
            } else {
                Paragraph nameP = new Paragraph(safe(content.getFullName()), nameFont);
                document.add(nameP);
                if (hasText(content.getHeadline())) {
                    Paragraph headP = new Paragraph(content.getHeadline(), headlineFont);
                    headP.setSpacingBefore(2);
                    document.add(headP);
                }
                if (hasText(contactLine)) {
                    Paragraph contP = new Paragraph(contactLine, contactFont);
                    contP.setSpacingBefore(3);
                    contP.setSpacingAfter(6);
                    document.add(contP);
                }
                LineSeparator ls = new LineSeparator(1.5f, 100f, accentColor, Element.ALIGN_CENTER, -2);
                document.add(new Chunk(ls));
                document.add(new Paragraph(" "));
            }

            if (hasText(content.getSummary())) {
                addSectionHeader(document, "PROFESSIONAL SUMMARY", sectionFont, accentColor);
                Paragraph p = new Paragraph(content.getSummary(), bodyFont);
                p.setLeading(13.5f);
                p.setSpacingAfter(6);
                document.add(p);
            }

            if ((content.getTechnicalSkills() != null && !content.getTechnicalSkills().isEmpty())
                    || (content.getSoftSkills() != null && !content.getSoftSkills().isEmpty())) {
                addSectionHeader(document, "SKILLS", sectionFont, accentColor);
                if (content.getTechnicalSkills() != null && !content.getTechnicalSkills().isEmpty()) {
                    Paragraph tech = new Paragraph();
                    tech.add(new Chunk("Technical Skills: ", itemTitleFont));
                    tech.add(new Chunk(String.join(", ", content.getTechnicalSkills()), bodyFont));
                    tech.setSpacingAfter(3);
                    document.add(tech);
                }
                if (content.getSoftSkills() != null && !content.getSoftSkills().isEmpty()) {
                    Paragraph soft = new Paragraph();
                    soft.add(new Chunk("Core Competencies: ", itemTitleFont));
                    soft.add(new Chunk(String.join(", ", content.getSoftSkills()), bodyFont));
                    soft.setSpacingAfter(6);
                    document.add(soft);
                }
            }

            if (content.getExperience() != null && !content.getExperience().isEmpty()) {
                addSectionHeader(document, "EXPERIENCE", sectionFont, accentColor);
                for (ResumeContentDto.ResumeExperienceItem exp : content.getExperience()) {
                    Paragraph title = new Paragraph(safe(exp.getJobTitle()) + " — " + safe(exp.getCompany()), itemTitleFont);
                    document.add(title);
                    String meta = joinNonBlank(" | ", exp.getType(), exp.getLocation(), exp.getDuration());
                    if (hasText(meta)) {
                        document.add(new Paragraph(meta, itemSubFont));
                    }
                    if (hasText(exp.getDescription())) {
                        addBulletLines(document, exp.getDescription(), bodyFont);
                    }
                    document.add(spacer(4));
                }
            }

            if (content.getProjects() != null && !content.getProjects().isEmpty()) {
                addSectionHeader(document, "PROJECTS", sectionFont, accentColor);
                for (ResumeContentDto.ResumeProjectItem proj : content.getProjects()) {
                    Paragraph title = new Paragraph(safe(proj.getTitle())
                            + (hasText(proj.getTechStack()) ? "  (" + proj.getTechStack() + ")" : ""), itemTitleFont);
                    document.add(title);
                    if (hasText(proj.getDescription())) {
                        addBulletLines(document, proj.getDescription(), bodyFont);
                    }
                    if (hasText(proj.getHighlights())) {
                        addBulletLines(document, proj.getHighlights(), bodyFont);
                    }
                    document.add(spacer(4));
                }
            }

            if (content.getEducation() != null && !content.getEducation().isEmpty()) {
                addSectionHeader(document, "EDUCATION", sectionFont, accentColor);
                for (ResumeContentDto.ResumeEducationItem edu : content.getEducation()) {
                    Paragraph deg = new Paragraph(safe(edu.getDegree()) + " — " + safe(edu.getInstitution()), itemTitleFont);
                    document.add(deg);
                    String meta = joinNonBlank(" | ", edu.getDuration(), hasText(edu.getGrade()) ? "Grade: " + edu.getGrade() : null);
                    if (hasText(meta)) {
                        Paragraph m = new Paragraph(meta, itemSubFont);
                        m.setSpacingAfter(4);
                        document.add(m);
                    }
                }
            }

            if (content.getCertifications() != null && !content.getCertifications().isEmpty()) {
                addSectionHeader(document, "CERTIFICATIONS", sectionFont, accentColor);
                for (ResumeContentDto.ResumeCertificationItem cert : content.getCertifications()) {
                    String line = "• " + safe(cert.getName())
                            + (hasText(cert.getIssuer()) ? " — " + cert.getIssuer() : "")
                            + (hasText(cert.getIssueDate()) ? " (" + cert.getIssueDate() + ")" : "");
                    Paragraph p = new Paragraph(line, bodyFont);
                    p.setSpacingAfter(2);
                    document.add(p);
                }
            }

            if (hasText(content.getAchievements())) {
                addSectionHeader(document, "ACHIEVEMENTS", sectionFont, accentColor);
                addBulletLines(document, content.getAchievements(), bodyFont);
            }

            document.close();
            return baos.toByteArray();
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to generate PDF resume: " + ex.getMessage());
        }
    }

    private void addSectionHeader(Document doc, String title, Font font, Color lineColor) throws DocumentException {
        Paragraph header = new Paragraph(title, font);
        header.setSpacingBefore(6);
        header.setSpacingAfter(3);
        doc.add(header);
        LineSeparator ls = new LineSeparator(0.75f, 100f, new Color(203, 213, 225), Element.ALIGN_CENTER, 2);
        doc.add(new Chunk(ls));
        Paragraph gap = new Paragraph(" ");
        gap.setLeading(4f);
        doc.add(gap);
    }

    private void addBulletLines(Document doc, String text, Font font) throws DocumentException {
        for (String rawLine : text.split("\\r?\\n|;")) {
            String line = rawLine.trim();
            if (!line.isEmpty()) {
                if (!line.startsWith("•") && !line.startsWith("-")) {
                    line = "• " + line;
                }
                Paragraph p = new Paragraph(line, font);
                p.setIndentationLeft(8);
                p.setLeading(13f);
                p.setSpacingAfter(1.5f);
                doc.add(p);
            }
        }
    }

    private Paragraph spacer(float leading) {
        Paragraph p = new Paragraph(" ");
        p.setLeading(leading);
        return p;
    }

    private String joinNonBlank(String sep, String... values) {
        if (values == null) return "";
        return Arrays.stream(values)
                .filter(this::hasText)
                .collect(Collectors.joining(sep));
    }

    private boolean hasText(String s) {
        return s != null && !s.isBlank();
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }
}
