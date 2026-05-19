package io.github.iamharsimranjeet.vid_harbor.infra.video.props;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "min-io")
public record MinIoProperties(
        String endpointUri,
        String region,
        String accessKey,
        String secretKey
) {}
