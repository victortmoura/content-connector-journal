package content_connector.sink;

import content_connector.model.target.SearchDocument;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class ConsoleSink implements DataSink {

    @Override
    public void write(List<SearchDocument> documents) {
        documents.forEach(doc ->
                System.out.println("✅ Indexed Document ID: " + doc.id() + " | Title: " + doc.title())
        );
    }
}