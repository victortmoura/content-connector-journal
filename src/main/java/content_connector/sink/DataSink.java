package content_connector.sink;

import content_connector.model.target.SearchDocument;
import java.util.List;

public interface DataSink {
    void write(List<SearchDocument> documents);
}