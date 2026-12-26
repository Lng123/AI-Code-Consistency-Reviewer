package com.reviewer.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.reviewer.model.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReviewService {
    static final int MAX_CHARS = 8000;
    private final AIService ai;
    private final ObjectMapper mapper;

    public ReviewService(AIService ai, ObjectMapper mapper) {
        this.ai = ai;
        this.mapper = mapper;
    }

    public ReviewResponse review(ReviewRequest request) {
        check(request.existingCode(), "Existing code");
        check(request.proposedCode(), "Proposed code");
        return analyze(request.existingCode(), request.proposedCode());
    }

    ReviewResponse analyze(String existing, String proposed) {
        String raw = ai.analyze(existing, proposed);
        try {
            ReviewResponse response = mapper.readValue(raw, ReviewResponse.class);
            if (response == null || blank(response.summary()) || response.findings() == null
                    || response.findings().stream().anyMatch(f -> f == null || f.category() == null
                        || f.severity() == null || blank(f.title())
                        || blank(f.description()) || blank(f.recommendation()))) {
                throw invalid();
            }
            return response;
        } catch (JsonProcessingException e) {
            throw invalid();
        }
    }

    private static void check(String code, String name) {
        if (blank(code)) throw bad(name + " is empty.");
        if (code.length() > MAX_CHARS) throw bad(name + " is over " + MAX_CHARS + " characters.");
    }

    private static boolean blank(String s) { return s == null || s.isBlank(); }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private static ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                "The model returned an invalid review. Try again or use another model.");
    }
}
