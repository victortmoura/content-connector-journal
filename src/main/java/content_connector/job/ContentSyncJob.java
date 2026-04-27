package content_connector.job;

import content_connector.client.DummyJsonClient;
import content_connector.config.ConnectorProperties;
import content_connector.model.source.DummyPostResponse;
import content_connector.model.target.SearchDocument;
import content_connector.sink.DataSink;
import content_connector.transformer.DocumentTransformer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ContentSyncJob {

    private static final Logger log = LoggerFactory.getLogger(ContentSyncJob.class);

    private final DummyJsonClient client;
    private final DocumentTransformer transformer;
    private final DataSink sink;
    private final ConnectorProperties properties;

    public ContentSyncJob(DummyJsonClient client,
                          DocumentTransformer transformer,
                          DataSink sink,
                          ConnectorProperties properties) {
        this.client = client;
        this.transformer = transformer;
        this.sink = sink;
        this.properties = properties;
    }

    public void runSync() {
        int skip = 0;
        int limit = properties.getApi().getBatchSize();
        int total = 0;
        int processedCount = 0;

        log.info("Starting Connector Journal sync process...");

        do {
            try {
                log.info("Fetching posts: skip={}, limit={}", skip, limit);
                DummyPostResponse response = client.fetchPosts(skip, limit);

                total = response.total();

                if (response.posts().isEmpty()) {
                    log.warn("Received empty posts array. Ending sync to prevent infinite loop.");
                    break;
                }

                List<SearchDocument> documents = response.posts().stream()
                        .map(transformer::toSearchDocument)
                        .toList();

                sink.write(documents);

                processedCount += documents.size();
                skip += limit;

                log.info("Successfully processed {}/{} documents.", processedCount, total);

            } catch (Exception e) {
                log.error("Fatal error during sync at skip position {}. Halting job to prevent data loss.", skip, e);
                throw new RuntimeException("Sync job failed at skip: " + skip, e);
            }

        } while (skip < total);

        log.info("✅ Sync completed successfully! Total documents indexed: {}", processedCount);
    }
}
