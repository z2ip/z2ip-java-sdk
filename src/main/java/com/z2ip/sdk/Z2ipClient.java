package com.z2ip.sdk;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

public class Z2ipClient {
    private final String apiKey;
    private final String baseUrl;
    private final HttpClient http;
    private final ObjectMapper json = new ObjectMapper();

    public Z2ipClient(String apiKey) { this(apiKey, "https://z2ip.com/api/v1"); }
    public Z2ipClient(String apiKey, String baseUrl) {
        this.apiKey = apiKey;
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(60)).build();
    }

    public static class ApiError extends IOException {
        public final int status;
        public final String body;
        ApiError(int status, String body) { super("Z2IP API returned HTTP " + status); this.status = status; this.body = body; }
    }

    private Map<String, Object> request(String method, String path, Object body) throws IOException, InterruptedException {
        var publisher = body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body));
        var request = HttpRequest.newBuilder(URI.create(baseUrl + path)).timeout(Duration.ofSeconds(60))
            .header("X-API-Key", apiKey).header("Content-Type", "application/json").header("Accept", "application/json")
            .method(method, publisher).build();
        var response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) throw new ApiError(response.statusCode(), response.body());
        return json.readValue(response.body(), new TypeReference<Map<String, Object>>() {});
    }

    public Map<String, Object> listIpRules() throws IOException, InterruptedException {
        return request("GET", "/resources/dynamic/ip-lists", null);
    }

    public Map<String, Object> addIpRules(Map<String, Object> body) throws IOException, InterruptedException {
        return request("POST", "/resources/dynamic/ip-lists/add", body);
    }

    public Map<String, Object> deleteIpRules(Map<String, Object> body) throws IOException, InterruptedException {
        return request("POST", "/resources/dynamic/ip-lists/delete", body);
    }

    public Map<String, Object> listBlockedDomains() throws IOException, InterruptedException {
        return request("GET", "/resources/dynamic/blocked-domains", null);
    }

    public Map<String, Object> addBlockedDomain(Map<String, Object> body) throws IOException, InterruptedException {
        return request("POST", "/resources/dynamic/blocked-domains/add", body);
    }

    public Map<String, Object> deleteBlockedDomain(Map<String, Object> body) throws IOException, InterruptedException {
        return request("POST", "/resources/dynamic/blocked-domains/delete", body);
    }

    public Map<String, Object> updateIpRemark(Map<String, Object> body) throws IOException, InterruptedException {
        return request("PATCH", "/resources/dynamic/ip-lists/remark", body);
    }

    public Map<String, Object> updateDomainRemark(Map<String, Object> body) throws IOException, InterruptedException {
        return request("PATCH", "/resources/dynamic/blocked-domains/remark", body);
    }
}
