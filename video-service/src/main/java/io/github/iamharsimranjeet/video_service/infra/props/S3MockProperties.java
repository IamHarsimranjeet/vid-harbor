package io.github.iamharsimranjeet.video_service.infra.props;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("s3-mock")
public record S3MockProperties(
   String endpointUri,
   String region,
   String accessKey,
   String secretKey,
   String rootDirectory,
   boolean retainFilesOnExit
) {}
