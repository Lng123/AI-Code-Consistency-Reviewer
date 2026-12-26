package com.reviewer.controller;

import com.reviewer.model.*;
import com.reviewer.service.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class ReviewController {
    private final ReviewService service;

    private final PrReviewService prService;

    public ReviewController(ReviewService service, PrReviewService prService) {
        this.service = service;
        this.prService = prService;
    }

    public record PrRequest(String url) {}

    @PostMapping("/api/reviews/pr")
    public PrReviewResponse reviewPr(@RequestBody PrRequest request) {
        return prService.review(request.url());
    }

    @PostMapping("/api/reviews")
    public ReviewResponse review(@RequestBody ReviewRequest request) {
        return service.review(request);
    }
}
