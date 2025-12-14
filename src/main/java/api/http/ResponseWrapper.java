package api.http;

import java.util.Optional;

public class ResponseWrapper<T> {
    private final int statusCode;
    private final T body;
    private final String rawBody;

    public ResponseWrapper(int statusCode, T body, String rawBody) {
        this.statusCode = statusCode;
        this.body = body;
        this.rawBody = rawBody;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public Optional<T> getBody() {
        return Optional.ofNullable(body);
    }

    public String getRawBody() {
        return rawBody;
    }

    public boolean isSuccess() {
        return statusCode >= 200 && statusCode < 300;
    }
}