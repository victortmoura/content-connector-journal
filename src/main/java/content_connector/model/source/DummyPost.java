package content_connector.model.source;

import java.util.List;

public record DummyPost(
        Long id,
        String title,
        String body,
        List<String> tags,
        Long userId
) {}