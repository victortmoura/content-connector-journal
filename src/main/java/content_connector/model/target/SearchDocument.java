package content_connector.model.target;

import java.time.Instant;
import java.util.List;

public record SearchDocument(
        String id,          // Converted to String (standard for search engines)
        String type,        // e.g., "post", "comment" (makes the index extensible)
        String title,       // Primary text for exact matches
        String content,     // Mapped from 'body' - Full text search
        List<String> tags,  // Useful for faceting/filtering on the UI
        String authorId,    // Mapped from 'userId'
        Instant crawledAt   // Audit field: when did the connector fetch this?
) {}