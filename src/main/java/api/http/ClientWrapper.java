package api.http;

import api.config.Config;
import utils.JsonUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

@Slf4j
public class ClientWrapper {
    private final HttpClient client;
    private final String baseUrl;

    public ClientWrapper() {
        this.baseUrl = Config.baseUrl();
        this.client = HttpClient.newBuilder()
                .connectTimeout(Config.connectTimeout())
                .build();
    }

    private URI buildUri(String path, Map<String, String> queryParams) {
        StringBuilder sb = new StringBuilder();
        sb.append(baseUrl);
        if (!path.startsWith("/")) sb.append("/");
        sb.append(path);
        if (queryParams != null && !queryParams.isEmpty()) {
            sb.append("?");
            queryParams.forEach((k, v) -> sb.append(k).append("=").append(v).append("&"));
            sb.setLength(sb.length() - 1);
        }
        return URI.create(sb.toString());
    }

    private HttpRequest.Builder requestBuilder(String path) {
        return HttpRequest.newBuilder()
                .uri(buildUri(path, null))
                .timeout(Config.requestTimeout());
    }

    public <T> ResponseWrapper<T> get(String path, Class<T> responseClass) {
        HttpRequest req = requestBuilder(path).GET().build();
        log.info("GET {}", req.uri());
        return sendAndMap(req, responseClass);
    }

    public <T> ResponseWrapper<T> post(String path, Object body, Class<T> responseClass) {
        String json = JsonUtils.toJson(body);
        HttpRequest req = requestBuilder(path)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        log.info("POST {} -> body: {}", req.uri(), json);
        return sendAndMap(req, responseClass);
    }

    public <T> ResponseWrapper<T> put(String path, Object body, Class<T> responseClass) {
        String json = JsonUtils.toJson(body);
        HttpRequest req = requestBuilder(path)
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();
        log.info("PUT {} -> body: {}", req.uri(), json);
        return sendAndMap(req, responseClass);
    }

    public <T> ResponseWrapper<T> delete(String path, Class<T> responseClass) {
        HttpRequest req = requestBuilder(path).DELETE().build();
        log.info("DELETE {}", req.uri());
        return sendAndMap(req, responseClass);
    }

    // Generic version when response is a collection or complex generic type
    public <T> ResponseWrapper<T> get(String path, TypeReference<T> typeReference) {
        HttpRequest req = requestBuilder(path).GET().build();
        log.info("GET {}", req.uri());
        return sendAndMap(req, typeReference);
    }

    private <T> ResponseWrapper<T> sendAndMap(HttpRequest req, Class<T> responseClass) {
        try {
            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            String body = resp.body();
            log.info("Response {} -> body: {}", resp.statusCode(), body);
            if (body == null || body.isBlank()) {
                return new ResponseWrapper<>(resp.statusCode(), null, "");
            }
            T mapped = JsonUtils.fromJson(body, responseClass);
            return new ResponseWrapper<>(resp.statusCode(), mapped, body);
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Request failed: " + e.getMessage(), e);
        }
    }

    private <T> ResponseWrapper<T> sendAndMap(HttpRequest req, TypeReference<T> typeReference) {
        try {
            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            String body = resp.body();
            log.info("Response {} -> body: {}", resp.statusCode(), body);
            if (body == null || body.isBlank()) {
                return new ResponseWrapper<>(resp.statusCode(), null, "");
            }
            T mapped = JsonUtils.fromJson(body, typeReference);
            return new ResponseWrapper<>(resp.statusCode(), mapped, body);
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Request failed: " + e.getMessage(), e);
        }
    }
}