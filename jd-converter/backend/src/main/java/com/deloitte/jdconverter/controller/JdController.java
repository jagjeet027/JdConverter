package com.deloitte.jdconverter.controller;

import com.deloitte.jdconverter.model.JdData;
import com.deloitte.jdconverter.service.DocxGenerationService;
import com.deloitte.jdconverter.service.FileExtractionService;
import com.deloitte.jdconverter.service.GroqService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/jd")
public class JdController {

    private final FileExtractionService fileExtractionService;
    private final GroqService groqService;
    private final DocxGenerationService docxGenerationService;
    private final ObjectMapper objectMapper;

    public JdController(FileExtractionService fileExtractionService,
                        GroqService groqService,
                        DocxGenerationService docxGenerationService) {
        this.fileExtractionService = fileExtractionService;
        this.groqService = groqService;
        this.docxGenerationService = docxGenerationService;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * POST /api/jd/convert
     * Accepts a PDF or DOCX file, extracts text, parses via Groq AI,
     * and returns a Deloitte-formatted DOCX file.
     */
    @PostMapping(value = "/convert", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> convertJd(@RequestParam("file") MultipartFile file) {
        try {
            // Step 1: Extract raw text
            String rawText = fileExtractionService.extractText(file);

            // Step 2: Parse with Groq AI into structured JdData
            JdData jdData = groqService.parseJdWithAI(rawText);

            // Step 3: Generate Deloitte-format DOCX
            byte[] docxBytes = docxGenerationService.generateDeloitteJd(jdData);

            // Step 4: Return file
            String filename = buildFilename(jdData.getRoleTitle());
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document"));
            headers.setContentDisposition(
                ContentDisposition.attachment().filename(filename).build());
            headers.setContentLength(docxBytes.length);

            return new ResponseEntity<>(docxBytes, headers, HttpStatus.OK);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Conversion failed: " + e.getMessage()));
        }
    }

    /**
     * POST /api/jd/preview
     * Returns the parsed JD data as JSON (for preview in the frontend).
     */
    @PostMapping(value = "/preview", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> previewJd(@RequestParam("file") MultipartFile file) {
        try {
            String rawText = fileExtractionService.extractText(file);
            JdData jdData = groqService.parseJdWithAI(rawText);
            return ResponseEntity.ok(jdData);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * GET /api/jd/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "JD Converter"));
    }

    private String buildFilename(String roleTitle) {
        if (roleTitle == null || roleTitle.isBlank()) return "Deloitte_JD.docx";
        String safe = roleTitle.replaceAll("[^a-zA-Z0-9\\s_-]", "")
                               .replaceAll("\\s+", "_");
        return "Deloitte_JD_" + safe + ".docx";
    }
}
