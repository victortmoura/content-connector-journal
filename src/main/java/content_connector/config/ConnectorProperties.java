package content_connector.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@Data
@ConfigurationProperties(prefix = "connector")
public class ConnectorProperties {

    private Api api = new Api();
    private RateLimit rateLimit = new RateLimit();
    private Retry retry = new Retry();

    @Data
    public static class Api {
        private String baseUrl;
        private String postsEndpoint;
        private int batchSize;
    }

    @Data
    public static class RateLimit {
        private int requestsPerMinute;
        private Duration refreshPeriod;
        private Duration timeoutDuration;
    }

    @Data
    public static class Retry {
        private int maxAttempts;
        private Duration waitDuration;
    }
}
