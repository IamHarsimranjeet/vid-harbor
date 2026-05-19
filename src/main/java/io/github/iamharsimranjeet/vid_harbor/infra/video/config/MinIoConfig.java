package io.github.iamharsimranjeet.vid_harbor.infra.video.config;

import io.github.iamharsimranjeet.vid_harbor.infra.video.props.MinIoProperties;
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

@ConditionalOnProperty(name = "content-storage", havingValue = "min-io")
@Configuration
@EnableConfigurationProperties(MinIoProperties.class)
public class MinIoConfig {
    private final MinIoProperties properties;

    public MinIoConfig(MinIoProperties properties) {
        this.properties = properties;
    }

    @Bean
    public S3Client s3Client() {
        return S3Client.builder()
                .endpointOverride(URI.create(this.properties.endpointUri()))
                .region(Region.of(this.properties.region()))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(this.properties.accessKey(), this.properties.secretKey())))
                .serviceConfiguration(S3Configuration.builder()
                        .pathStyleAccessEnabled(true) //required for MinIO
                        .build())
                .build();
    }

    @Bean
    public S3Presigner s3Presigner() {
        return S3Presigner.builder()
                .endpointOverride(URI.create(this.properties.endpointUri()))
                .region(Region.of(this.properties.region()))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(this.properties.accessKey(), this.properties.secretKey())))
                .serviceConfiguration(S3Configuration.builder()
                        .pathStyleAccessEnabled(true) //required for MinIO
                        .build())
                .build();
    }
}
