package io.github.iamharsimranjeet.video_service.infra.props;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "min-io")
public record MinIoProperties(
        String endpointUri,
        String region,
        String accessKey,
        String secretKey
) {}
