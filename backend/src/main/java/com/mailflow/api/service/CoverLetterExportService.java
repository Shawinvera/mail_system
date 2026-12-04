package com.mailflow.api.service;

import com.mailflow.api.domain.CoverLetter;
import com.mailflow.api.repository.CoverLetterRepository;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.NoSuchElementException;

/**
 * Exports a cover letter as a formatted DOCX file.
 */
@Service
public class CoverLetterExportService {

    private final CoverLetterRepository coverLetterRepository;

    public CoverLetterExportService(CoverLetterRepository coverLetterRepository) {
        this.coverLetterRepository = coverLetterRepository;
    }

    public byte[] exportAsDocx(String sessionId, Long id) {
        CoverLetter letter = coverLetterRepository.findByIdAndSessionId(id, sessionId)
                .orElseThrow(() -> new NoSuchElementException("Cover letter not found."));

        try (XWPFDocument doc = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            // ── Document margins (720 twips = 0.5 inch) ──────────────────────
            doc.getDocument().getBody().addNewSectPr()
               .addNewPgMar()
               .setLeft(java.math.BigInteger.valueOf(1440));

            // ── Title: position @ company ─────────────────────────────────────
            XWPFParagraph title = doc.createParagraph();
            title.setSpacingAfter(120);
            XWPFRun titleRun = title.createRun();
            titleRun.setText(letter.getPosition() + " — " + letter.getCompany());
            titleRun.setBold(true);
            titleRun.setFontSize(13);
            titleRun.setFontFamily("Calibri");

            // ── Blank line ────────────────────────────────────────────────────
            doc.createParagraph();

            // ── Cover letter body (split on newlines to preserve paragraphs) ──
            String[] paragraphs = letter.getContent().split("\\n\\n+");
            for (String paragraph : paragraphs) {
                String trimmed = paragraph.trim();
                if (trimmed.isEmpty()) continue;

                XWPFParagraph p = doc.createParagraph();
                p.setSpacingAfter(160);

                XWPFRun run = p.createRun();
                run.setText(trimmed);
                run.setFontSize(11);
                run.setFontFamily("Calibri");
            }

            doc.write(out);
            return out.toByteArray();

        } catch (IOException e) {
            throw new IllegalStateException("Failed to generate DOCX: " + e.getMessage(), e);
        }
    }
}
