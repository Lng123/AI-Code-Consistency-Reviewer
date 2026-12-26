package com.reviewer.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class PrReviewTest {
    @Test
    void parsesPrLinks() {
        assertEquals(12, GitHubService.parse("https://github.com/a/b/pull/12/files").number());
        assertThrows(ResponseStatusException.class, () -> GitHubService.parse("https://example.com/a/b/pull/1"));
    }

    @Test
    void picksSameSuffixSameFolderFirst() {
        var all = List.of("x/UserService.java", "a/PayService.java", "a/Pay.java", "a/RefundService.java");
        assertEquals(List.of("a/PayService.java", "x/UserService.java"),
                PrReviewService.related("a/RefundService.java", all));
    }
}
