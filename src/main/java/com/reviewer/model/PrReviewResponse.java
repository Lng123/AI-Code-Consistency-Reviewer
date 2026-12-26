package com.reviewer.model;

import java.util.List;

public record PrReviewResponse(List<FileReview> files, List<String> skipped) {
    public record FileReview(String file, List<String> references, ReviewResponse review) {}
}
