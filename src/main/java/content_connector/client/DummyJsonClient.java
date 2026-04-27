package content_connector.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import content_connector.config.ConnectorProperties;
import content_connector.model.source.DummyPostResponse;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.retry.Retry;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Component
public class DummyJsonClient {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final ConnectorProperties properties;
    private final RateLimiter rateLimiter;
    private final Retry retry;

    public DummyJsonClient(ConnectorProperties properties,
                           RateLimiter dummyJsonRateLimiter,
                           Retry dummyJsonRetry,
                           ObjectMapper objectMapper) {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = objectMapper;
        this.properties = properties;
        this.rateLimiter = dummyJsonRateLimiter;
        this.retry = dummyJsonRetry;
    }

    public DummyPostResponse fetchPosts(int skip, int limit) {
        String url = properties.getApi().getBaseUrl() + properties.getApi().getPostsEndpoint()
                + "?skip=" + skip + "&limit=" + limit;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        return RateLimiter.decorateSupplier(rateLimiter,
                Retry.decorateSupplier(retry, () -> {
                    try {
                        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                        if (response.statusCode() >= 400) {
                            throw new RuntimeException("HTTP Error: " + response.statusCode());
                        }

                        return objectMapper.readValue(response.body(), DummyPostResponse.class);

                    } catch (Exception e) {
                        throw new RuntimeException("Failed to fetch posts", e);
                    }
                })
        ).get();
    }
}