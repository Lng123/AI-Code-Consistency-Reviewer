package com.reviewer.service;

import com.reviewer.model.PrReviewResponse;
import com.reviewer.model.PrReviewResponse.FileReview;
import java.util.*;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PrReviewService {
    private static final int MAX_FILES = 5, MAX_PATCH = 6000, MAX_REFERENCE = 10000;
    private final GitHubService github;
    private final ReviewService reviews;

    public PrReviewService(GitHubService github, ReviewService reviews) {
        this.github = github;
        this.reviews = reviews;
    }

    public PrReviewResponse review(String url) {
        var pull = github.fetch(url);
        var results = new ArrayList<FileReview>();
        var skipped = new ArrayList<String>();
        int attempted = 0;
        for (var change : pull.changes()) {
            String path = change.path();
            if (!path.endsWith(".java") || change.status().equals("removed")) {
                skipped.add(path + " (not a changed Java file)");
            } else if (change.patch().isBlank() || change.patch().length() > MAX_PATCH) {
                skipped.add(path + " (no diff, or diff too large)");
            } else if (attempted == MAX_FILES) {
                skipped.add(path + " (limit of " + MAX_FILES + " files)");
            } else {
                var reference = new StringBuilder();
                var used = new ArrayList<String>();
                if (!change.status().equals("added")) {
                    String old = github.content(pull, change.oldPath());
                    if (old.length() > MAX_REFERENCE) {
                        skipped.add(path + " (file too large)");
                        continue;
                    }
                    append(reference, used, change.oldPath(), old);
                }
                for (String other : related(change.oldPath(), pull.javaFiles())) {
                    String code = github.content(pull, other);
                    if (reference.length() + code.length() <= MAX_REFERENCE) append(reference, used, other, code);
                }
                if (used.isEmpty()) {
                    skipped.add(path + " (no reference code found)");
                    continue;
                }
                attempted++;
                try {
                    results.add(new FileReview(path, used, reviews.analyze(reference.toString(), change.patch())));
                } catch (ResponseStatusException e) {
                    if (e.getStatusCode().value() != 502) throw e;
                    skipped.add(path + " (model returned an invalid review)");
                }
            }
        }
        return new PrReviewResponse(results, skipped);
    }

    private static void append(StringBuilder reference, List<String> used, String path, String code) {
        reference.append("// FILE: ").append(path).append('\n').append(code).append('\n');
        used.add(path);
    }

    // Related = same class-name suffix (e.g. *Service.java), same folder first
    static List<String> related(String path, List<String> all) {
        var m = Pattern.compile("[A-Z][a-z0-9]*\\.java$").matcher(path);
        if (!m.find()) return List.of();
        String suffix = m.group(), folder = path.substring(0, path.lastIndexOf('/') + 1);
        return all.stream()
                .filter(p -> p.endsWith(suffix) && !p.equals(path))
                .sorted(Comparator.comparing((String p) -> !p.startsWith(folder)))
                .limit(2).toList();
    }
}
