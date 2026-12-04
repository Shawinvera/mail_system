package com.mailflow.api.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.stream.Collectors;

/**
 * Extracts plain text from uploaded PDF and DOCX CV files.
 */
@Component
public class CvTextExtractor {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5 MB

    public String extract(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file is empty.");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File exceeds maximum allowed size of 5 MB.");
        }

        String originalName = file.getOriginalFilename() != null
                ? file.getOriginalFilename().toLowerCase()
                : "";

        try {
            if (originalName.endsWith(".pdf")) {
                return extractFromPdf(file.getBytes());
            } else if (originalName.endsWith(".docx")) {
                return extractFromDocx(file.getInputStream());
            } else {
                throw new IllegalArgumentException(
                        "Unsupported file type. Please upload a PDF or DOCX file.");
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read file: " + e.getMessage(), e);
        }
    }

    private String extractFromPdf(byte[] bytes) throws IOException {
        try (PDDocument document = Loader.loadPDF(bytes)) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document).strip();
            if (text.isBlank()) {
                throw new IllegalArgumentException(
                        "Could not extract text from this PDF. It may be image-based. "
                        + "Please use a text-based PDF or convert to DOCX.");
            }
            return text;
        }
    }

    private String extractFromDocx(InputStream stream) throws IOException {
        try (XWPFDocument doc = new XWPFDocument(stream)) {
            String text = doc.getParagraphs().stream()
                    .map(XWPFParagraph::getText)
                    .collect(Collectors.joining("\n"))
                    .strip();
            if (text.isBlank()) {
                throw new IllegalArgumentException(
                        "Could not extract text from this DOCX file. The document appears to be empty.");
            }
            return text;
        }
    }
}
