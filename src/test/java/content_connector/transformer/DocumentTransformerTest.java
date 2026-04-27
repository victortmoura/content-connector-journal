package content_connector.transformer;

import content_connector.model.source.DummyPost;
import content_connector.model.target.SearchDocument;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DocumentTransformerTest {

    private final DocumentTransformer transformer = new DocumentTransformer();

    @Test
    void shouldTransformDummyPostToSearchDocument() {
        DummyPost sourcePost = new DummyPost(1L, "Test Title", "Test Body", List.of("news", "tech"), 99L);

        SearchDocument result = transformer.toSearchDocument(sourcePost);

        assertEquals("1", result.id());
        assertEquals("post", result.type());
        assertEquals("Test Title", result.title());
        assertEquals("Test Body", result.content());
        assertEquals(List.of("news", "tech"), result.tags());
        assertEquals("99", result.authorId());
        assertNotNull(result.crawledAt());
    }
}