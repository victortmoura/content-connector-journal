package content_connector.job;

import content_connector.client.DummyJsonClient;
import content_connector.config.ConnectorProperties;
import content_connector.model.source.DummyPost;
import content_connector.model.source.DummyPostResponse;
import content_connector.model.target.SearchDocument;
import content_connector.sink.DataSink;
import content_connector.transformer.DocumentTransformer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContentSyncJobTest {

    @Mock
    private DummyJsonClient client;
    @Mock
    private DocumentTransformer transformer;
    @Mock
    private DataSink sink;

    private ConnectorProperties properties;
    private ContentSyncJob job;

    @BeforeEach
    void setUp() {
        properties = new ConnectorProperties();
        properties.getApi().setBatchSize(2);
        job = new ContentSyncJob(client, transformer, sink, properties);
    }

    @Test
    void shouldFetchAndProcessAllPagesSuccessfully() {
        DummyPost post1 = new DummyPost(1L, "T1", "B1", List.of(), 1L);
        DummyPost post2 = new DummyPost(2L, "T2", "B2", List.of(), 1L);
        DummyPostResponse page1 = new DummyPostResponse(List.of(post1, post2), 2, 0, 2);

        when(client.fetchPosts(0, 2)).thenReturn(page1);
        when(transformer.toSearchDocument(any())).thenReturn(
                new SearchDocument("1", "post", "T", "B", List.of(), "1", Instant.now())
        );

        job.runSync();

        verify(client, times(1)).fetchPosts(0, 2);
        verify(transformer, times(2)).toSearchDocument(any());
        verify(sink, times(1)).write(anyList());
    }

    @Test
    void shouldHaltAndThrowExceptionWhenClientFails() {
        when(client.fetchPosts(anyInt(), anyInt())).thenThrow(new RuntimeException("API Down"));

        assertThrows(RuntimeException.class, () -> job.runSync());
        verify(sink, never()).write(anyList());
    }
}