package com.reviewer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reviewer.model.ReviewRequest;
import com.reviewer.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class ReviewServiceTest {
    private final AIService ai = mock(AIService.class);
    private final ReviewService service = new ReviewService(ai, new ObjectMapper());

    @Test
    void acceptsValidReview() {
        when(ai.analyze("a", "b")).thenReturn("{\"summary\":\"ok\",\"findings\":[]}");
        assertTrue(service.review(new ReviewRequest("a", "b")).findings().isEmpty());
    }

    @Test
    void rejectsMalformedAiOutput() {
        when(ai.analyze("a", "b")).thenReturn("not json");
        var e = assertThrows(ResponseStatusException.class, () -> service.review(new ReviewRequest("a", "b")));
        assertEquals(502, e.getStatusCode().value());
    }

    @Test
    void rejectsEmptyInput() {
        assertThrows(ResponseStatusException.class, () -> service.review(new ReviewRequest(" ", "b")));
        verifyNoInteractions(ai);
    }
}
