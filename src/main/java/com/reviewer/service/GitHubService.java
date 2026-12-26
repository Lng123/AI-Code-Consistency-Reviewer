package com.reviewer.service;

import com.fasterxml.jackson.databind.JsonNode;
import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.*;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class GitHubService {
    private static final Pattern PR = Pattern.compile(
            "(?:https://)?github\\.com/([\\w.-]+)/([\\w.-]+)/pull/(\\d{1,9})(?:[/?#].*)?");

    public record Ref(String owner, String repo, int number) {}
    public record Change(String path, String oldPath, String status, String patch) {}
    public record Pull(Ref ref, String baseSha, List<Change> changes, List<String> javaFiles) {}

    private final RestClient client;

    public GitHubService() {
        var factory = new JdkClientHttpRequestFactory(HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .followRedirects(HttpClient.Redirect.NORMAL).build());
        factory.setReadTimeout(Duration.ofSeconds(30));
        client = RestClient.builder().requestFactory(factory).build();
    }

    static Ref parse(String url) {
        var m = PR.matcher(url == null ? "" : url.trim());
        if (!m.matches()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Enter a link like https://github.com/owner/repo/pull/12");
        return new Ref(m.group(1), m.group(2), Integer.parseInt(m.group(3)));
    }

    public Pull fetch(String url) {
        Ref ref = parse(url);
        String api = "https://api.github.com/repos/" + ref.owner() + "/" + ref.repo();
        JsonNode pr = get(URI.create(api + "/pulls/" + ref.number()), JsonNode.class);
        JsonNode compare = get(URI.create(api + "/compare/" + pr.at("/base/sha").asText()
                + "..." + pr.at("/head/sha").asText()), JsonNode.class);
        String baseSha = compare.at("/merge_base_commit/sha").asText();

        var changes = new ArrayList<Change>();
        for (JsonNode f : compare.path("files")) {
            String path = f.path("filename").asText();
            changes.add(new Change(path, f.path("previous_filename").asText(path),
                    f.path("status").asText(), f.path("patch").asText()));
        }
        var javaFiles = new ArrayList<String>();
        for (JsonNode f : get(URI.create(api + "/git/trees/" + baseSha + "?recursive=1"), JsonNode.class).path("tree")) {
            if (f.path("path").asText().endsWith(".java")) javaFiles.add(f.path("path").asText());
        }
        return new Pull(ref, baseSha, changes, javaFiles);
    }

    public String content(Pull pull, String path) {
        URI uri = UriComponentsBuilder.fromUriString("https://raw.githubusercontent.com")
                .pathSegment(pull.ref().owner(), pull.ref().repo(), pull.baseSha())
                .path("/" + path).build().encode().toUri();
        return get(uri, String.class);
    }

    private <T> T get(URI uri, Class<T> type) {
        try {
            return client.get().uri(uri).retrieve().body(type);
        } catch (HttpClientErrorException e) {
            int code = e.getStatusCode().value();
            if (code == 403 || code == 429) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "GitHub refused the request, probably its rate limit. Try again later.");
            if (code == 404) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "PR not found, or the repository is private.");
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "GitHub returned an error.");
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not read from GitHub.");
        }
    }
}
