package sit.int221.backend.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;

@Configuration
public class GoogleCloudStorageConfig {

    @Value("${gcp.project.id}")
    private String projectId;

    @Value("${gcp.storage.credentials.path}")
    private String credentialsPath;

    @Bean
    public Storage storage() throws IOException {
        GoogleCredentials credentials;
        
        if (credentialsPath.startsWith("classpath:")) {
            // Load from classpath (for development)
            String resourcePath = credentialsPath.substring("classpath:".length());
            InputStream inputStream = new ClassPathResource(resourcePath).getInputStream();
            credentials = GoogleCredentials.fromStream(inputStream);
        } else {
            // Load from file system (for production)
            credentials = GoogleCredentials.fromStream(
                new java.io.FileInputStream(credentialsPath)
            );
        }

        return StorageOptions.newBuilder()
                .setProjectId(projectId)
                .setCredentials(credentials)
                .build()
                .getService();
    }
}

