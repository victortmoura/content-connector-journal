package content_connector;

import content_connector.config.ConnectorProperties;
import content_connector.job.ContentSyncJob;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@EnableConfigurationProperties(ConnectorProperties.class)
@SpringBootApplication
public class ContentConnectorApplication implements CommandLineRunner {

	public static void main(String[] args) {
		SpringApplication.run(ContentConnectorApplication.class, args);
	}

	private final ContentSyncJob syncJob;

	public ContentConnectorApplication(ContentSyncJob syncJob) {
		this.syncJob = syncJob;
	}

	@Override
	public void run(String... args) {
		syncJob.runSync();
	}
}