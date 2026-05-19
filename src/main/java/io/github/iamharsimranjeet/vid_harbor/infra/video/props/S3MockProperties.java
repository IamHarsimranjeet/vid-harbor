package io.github.iamharsimranjeet.vid_harbor.infra.video.props;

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
