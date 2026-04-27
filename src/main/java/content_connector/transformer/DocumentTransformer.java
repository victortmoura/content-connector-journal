package content_connector.transformer;

import content_connector.model.source.DummyPost;
import content_connector.model.target.SearchDocument;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class DocumentTransformer {

    public SearchDocument toSearchDocument(DummyPost source) {
        return new SearchDocument(
                String.valueOf(source.id()),      // Search engines prefer String IDs
                "post",                           // Hardcoded type for this specific endpoint
                source.title(),
                source.body(),
                source.tags(),
                String.valueOf(source.userId()),
                Instant.now()                     // Stamp it with the current time
        );
    }
}