package io.github.iamharsimranjeet.vid_harbor.infra.video.service;

import jakarta.annotation.Nullable;

import java.util.NoSuchElementException;

public interface VideoContentService {
    UploadUrl generateUploadUrl(String key);

    ContentMetadata fetchDraftMetadata(String key);

    void commitUpload(String key) throws NoSuchElementException;

    @Nullable
    DownloadUrl generateDownloadUrl(String key);

    record UploadUrl (
            String key,
            String url,
            long expiresIn
    ) {}

    record ContentMetadata(
            String key,
            String mimeType,
            long length
    ) {}

    record DownloadUrl (
            String key,
            String url,
            long expiresIn
    ) {}
}
