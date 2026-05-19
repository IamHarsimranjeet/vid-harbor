package io.github.iamharsimranjeet.vid_harbor.infra.video.config;

import com.adobe.testing.s3mock.S3MockApplication;
import io.github.iamharsimranjeet.vid_harbor.infra.video.props.S3MockProperties;
import jakarta.annotation.Nullable;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.net.URI;

@ConditionalOnProperty(name = "content-storage", havingValue = "s3-mock")
@Configuration
@EnableConfigurationProperties(S3MockProperties.class)
public class S3MockConfig {
    private final S3MockProperties properties;

    public S3MockConfig(S3MockProperties properties) {
        this.properties = properties;
    }

    @Nullable
    private S3MockApplication s3MockApplication;

    @PostConstruct
    public void init() {
        int endpointPort = URI.create(this.properties.endpointUri()).getPort();
        if (endpointPort <= 0)
            throw new IllegalArgumentException("expecting a valid port value where the S3Mock server needs to be started");

        this.s3MockApplication = S3MockApplication.start(
                /*
                S3Mock always start connectors on two ports,
                    First with server.port(HTTPS[Default=9191] or HTTP[Default=9090] based on server.ssl.endabled)
                    another with http.port (HTTP[Default=9090]
                */
                //disabled SSL to keep primary connector (server.port) on HTTP
                "--server.ssl.enabled=" + false,
                //port for primary connector
                "--server.port=" + endpointPort,
                //random port for secondary HTTP connector, must have random-available port to avoid conflicts
                "--http.port="+ 0,
                "--root=" + this.properties.rootDirectory(),
                "--retainFilesOnExit=" + this.properties.retainFilesOnExit());
    }

    @Bean
    public S3Client s3Client() {
        return S3Client.builder()
                .endpointOverride(URI.create(this.properties.endpointUri()))
                .region(Region.of(this.properties.region()))
                .serviceConfiguration(S3Configuration.builder()
                        .pathStyleAccessEnabled(true) //required for S3Mock
                        .build())
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(this.properties.accessKey(), this.properties.secretKey())))
                .build();
    }

    @Bean
    public S3Presigner s3Presigner() {
        return S3Presigner.builder()
                .endpointOverride(URI.create(this.properties.endpointUri()))
                .region(Region.of(this.properties.region()))
                .serviceConfiguration(S3Configuration.builder()
                        .pathStyleAccessEnabled(true) //required for S3Mock
                        .build())
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(this.properties.accessKey(), this.properties.secretKey())))
                .build();
    }

    @PreDestroy
    public void dispose() {
        if (this.s3MockApplication != null)
            this.s3MockApplication.stop();
    }
}
