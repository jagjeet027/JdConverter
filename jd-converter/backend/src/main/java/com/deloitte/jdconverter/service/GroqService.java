package com.deloitte.jdconverter.service;

import com.deloitte.jdconverter.model.JdData;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GroqService {

    @Value("${groq.api.key}")
    private String apiKey;

    @Value("${groq.api.url:https://api.groq.com/openai/v1/chat/completions}")
    private String apiUrl;

    @Value("${groq.model:llama3-70b-8192}")
    private String model;

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    public GroqService() {
        this.webClient   = WebClient.builder().build();
        this.objectMapper = new ObjectMapper();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  PUBLIC API
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Sends the raw JD text to Groq and returns a populated {@link JdData}.
     * Falls back to a safe default object if anything goes wrong.
     */
    public JdData parseJdWithAI(String rawText) {
        String systemPrompt = buildSystemPrompt();
        String userMessage  = "Extract structured information from this Job Description:\n\n"
                + truncate(rawText, 6000);   // stay within context window

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model",       model);
        requestBody.put("temperature", 0.05);            // near-deterministic
        requestBody.put("max_tokens",  2500);
        requestBody.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user",   "content", userMessage)
        ));

        try {
            String response = webClient.post()
                    .uri(apiUrl)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            if (response == null) return buildFallback("Empty response from Groq API");

            JsonNode root    = objectMapper.readTree(response);
            String   content = root.path("choices").get(0)
                    .path("message").path("content").asText();

            // Strip markdown fences if the model wrapped output in ```json … ```
            content = stripMarkdownFences(content);

            return objectMapper.readValue(content, JdData.class);

        } catch (WebClientResponseException e) {
            return buildFallback("Groq API HTTP error " + e.getStatusCode() + ": " + e.getResponseBodyAsString());
        } catch (Exception e) {
            return buildFallback("Parse error: " + e.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  PROMPT
    // ══════════════════════════════════════════════════════════════════════════

    private String buildSystemPrompt() {
        return """
            You are an expert HR analyst specialising in Deloitte India job descriptions.

            Your task: extract structured information from the provided Job Description text
            and return it as a SINGLE valid JSON object — no markdown, no preamble, no trailing text.

            JSON schema (all fields required; use empty string "" or [] if not found):
            {
              "function":             "Top-level Deloitte function, e.g. Technology / Risk Advisory / Consulting",
              "serviceArea":          "Service area, e.g. Data & Analytics / Cyber / Cloud",
              "subServiceArea":       "Sub-service area or practice, e.g. Big Data Platforms / Crisis Resilience",
              "roleTitle":            "Exact job title as written in the JD",
              "jobLevel":             "Grade or level, e.g. Analyst / Assistant Manager / Manager / Senior Manager",
              "teamDescription":      "2-3 sentence description of the team and its mission",
              "workProfile":          "One sentence starting with: As a [role] in our [team] you will...",
              "roleDescription":      "1-2 sentence summary of the role's primary purpose",
              "responsibilities":     ["responsibility 1", "responsibility 2", "..."],
              "desiredQualifications":["required skill or tool 1", "required skill 2", "..."],
              "experience":           "Required experience, e.g. 4+ years in data engineering",
              "education":            "Required education, e.g. Bachelor's degree in Computer Science or equivalent",
              "certifications":       ["certification 1", "certification 2"],
              "location":             "Base location, e.g. PAN India / Bengaluru / Mumbai",
              "wayOfWorking":         "e.g. Hybrid / Remote / In-office"
            }

            Rules:
            - Infer function / serviceArea / subServiceArea from context if not stated explicitly.
            - responsibilities must be individual actionable items (split compound sentences).
            - desiredQualifications must list skills, tools, languages, frameworks — not experience years.
            - certifications: include only professional certifications; empty array [] if none.
            - Never include red/yellow instructional text found in Deloitte template placeholders.
            - Output ONLY the JSON object. Any other text will break the parser.
            """;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  HELPERS
    // ══════════════════════════════════════════════════════════════════════════

    private String stripMarkdownFences(String text) {
        if (text == null) return "{}";
        text = text.trim();
        if (text.startsWith("```")) {
            text = text.replaceAll("^```[a-zA-Z]*\\r?\\n?", "")
                    .replaceAll("\\r?\\n?```$", "")
                    .trim();
        }
        return text;
    }

    private String truncate(String text, int maxChars) {
        if (text == null)             return "";
        if (text.length() <= maxChars) return text;
        return text.substring(0, maxChars) + "\n[... truncated ...]";
    }

    /**
     * Safe default JdData used when the AI call fails for any reason.
     * Logs the reason so operators can diagnose issues.
     */
    private JdData buildFallback(String reason) {
        System.err.println("[GroqService] Falling back to default JdData. Reason: " + reason);

        JdData fb = new JdData();
        fb.setRoleTitle("Job Description");
        fb.setFunction("Technology");
        fb.setServiceArea("Consulting");
        fb.setSubServiceArea("Digital");
        fb.setTeamDescription(
                "Our team delivers innovative technology solutions that help clients "
                        + "transform their businesses and stay ahead in a rapidly changing world.");
        fb.setWorkProfile("In this role, you will contribute to impactful client projects.");
        fb.setRoleDescription("Please review the attached role details for full information.");
        fb.setResponsibilities(List.of("As described in the original document"));
        fb.setDesiredQualifications(List.of("As described in the original document"));
        fb.setExperience("Relevant experience required");
        fb.setEducation("Bachelor\u2019s degree or equivalent");
        fb.setCertifications(new ArrayList<>());
        fb.setLocation("PAN India");
        fb.setWayOfWorking("Hybrid");
        return fb;
    }
}