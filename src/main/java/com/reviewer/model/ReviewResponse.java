package com.reviewer.model;

import java.util.List;

public record ReviewResponse(String summary, List<ReviewFinding> findings) {}
