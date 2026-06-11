package com.deloitte.jdconverter.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

/**
 * Extracts plain text from uploaded PDF or DOCX files.
 * Supports any valid PDF or DOCX regardless of content/structure.
 */
@Service
public class FileExtractionService {

    private static final long MAX_FILE_SIZE = 20 * 1024 * 1024L; // 20 MB guard

    /**
     * Extracts all readable text from the given multipart file.
     *
     * @param file The uploaded file (PDF or DOCX only)
     * @return Extracted plain text
     * @throws IOException              If reading/parsing fails
     * @throws IllegalArgumentException If file type is unsupported or file is too large
     */
    public String extractText(MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new IllegalArgumentException("Uploaded file has no name.");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "File is too large (" + (file.getSize() / 1024 / 1024) + " MB). "
                            + "Maximum allowed size is 20 MB.");
        }

        String lower = originalFilename.toLowerCase();

        if (lower.endsWith(".pdf")) {
            return extractFromPdf(file.getBytes());
        } else if (lower.endsWith(".docx")) {
            return extractFromDocx(file.getInputStream());
        } else if (lower.endsWith(".doc")) {
            throw new IllegalArgumentException(
                    "Legacy .doc format is not supported. Please save as .docx and re-upload.");
        } else {
            throw new IllegalArgumentException(
                    "Unsupported file type: \"" + originalFilename + "\". "
                            + "Only PDF (.pdf) and Word (.docx) files are accepted.");
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  PRIVATE EXTRACTORS
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Extracts text from a PDF using Apache PDFBox.
     * Buffers bytes before loading to avoid InputStream-vs-RandomAccessRead issues
     * that affect some PDFBox versions.
     */
    private String extractFromPdf(byte[] bytes) throws IOException {
        try (PDDocument document = Loader.loadPDF(bytes)) {
            if (document.isEncrypted()) {
                throw new IllegalArgumentException(
                        "The uploaded PDF is password-protected. "
                                + "Please provide an unencrypted version.");
            }
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);   // improves multi-column layout extraction
            return normalise(stripper.getText(document));
        }
    }

    /**
     * Extracts text from a DOCX using Apache POI.
     * Includes text from all body paragraphs, tables, and text boxes.
     */
    private String extractFromDocx(InputStream inputStream) throws IOException {
        try (XWPFDocument document = new XWPFDocument(inputStream);
             XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {
            return normalise(extractor.getText());
        }
    }

    /**
     * Normalises whitespace: collapses multiple blank lines to a single blank line
     * and trims leading/trailing whitespace.
     */
    private String normalise(String text) {
        if (text == null) return "";
        // Replace 3+ consecutive newlines with 2 (preserves paragraph breaks)
        return text.replaceAll("(\r?\n){3,}", "\n\n").trim();
    }
}