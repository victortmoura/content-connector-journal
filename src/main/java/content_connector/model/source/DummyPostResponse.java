package content_connector.model.source;

import java.util.List;

public record DummyPostResponse(
        List<DummyPost> posts,
        int total,
        int skip,
        int limit
) {}