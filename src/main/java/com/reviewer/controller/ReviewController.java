package com.reviewer.controller;

import com.reviewer.model.*;
import com.reviewer.service.ReviewService;
import org.springframework.web.bind.annotation.*;

@RestController
public class ReviewController {
    private final ReviewService service;

    public ReviewController(ReviewService service) { this.service = service; }

    @PostMapping("/api/reviews")
    public ReviewResponse review(@RequestBody ReviewRequest request) {
        return service.review(request);
    }
}
