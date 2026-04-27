package content_connector.config;

import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

import static content_connector.config.ConnectorProperties.*;

@Configuration
public class ResilienceConfiguration {

    @Bean
    public RateLimiter dummyJsonRateLimiter(ConnectorProperties properties) {
        RateLimit rateLimit = properties.getRateLimit();
        RateLimiterConfig config = RateLimiterConfig.custom()
                .limitRefreshPeriod(rateLimit.getRefreshPeriod())
                .limitForPeriod(rateLimit.getRequestsPerMinute())
                .timeoutDuration(rateLimit.getTimeoutDuration())
                .build();
        return RateLimiter.of("dummyJsonRateLimiter", config);
    }

    @Bean
    public Retry dummyJsonRetry(ConnectorProperties properties) {
        ConnectorProperties.Retry retry = properties.getRetry();
        RetryConfig config = RetryConfig.custom()
                .maxAttempts(retry.getMaxAttempts())
                .waitDuration(retry.getWaitDuration())
                .retryExceptions(Exception.class)
                .build();
        return Retry.of("dummyJsonRetry", config);
    }
}