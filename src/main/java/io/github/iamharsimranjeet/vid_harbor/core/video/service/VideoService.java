package io.github.iamharsimranjeet.vid_harbor.core.video.service;

import io.github.iamharsimranjeet.vid_harbor.core.video.model.Video;
import io.github.iamharsimranjeet.vid_harbor.infra.video.entity.VideoEntity;
import io.github.iamharsimranjeet.vid_harbor.infra.video.repository.VideoRepository;
import io.github.iamharsimranjeet.vid_harbor.infra.video.service.VideoContentService;
import jakarta.annotation.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class VideoService {
    private final Logger log = LoggerFactory.getLogger(VideoService.class);
    private final VideoRepository repository;
    private final VideoContentService contentService;

    public VideoService(VideoRepository repository, VideoContentService contentService) {
        this.repository = repository;
        this.contentService = contentService;
    }

    public InitiateUploadResult initiateUpload() {
        log.info("initiating upload");

        String contentId = generateNewContentId();
        VideoContentService.UploadUrl uploadUrl = this.contentService.generateUploadUrl(contentId);
        return new InitiateUploadResult(
                contentId,
                uploadUrl.url(),
                uploadUrl.expiresIn()
        );
    }

    private String generateNewContentId() {
        return UUID.randomUUID().toString();
    }

    private Video createVideo(String contentId, String title, @Nullable String description)
            throws IllegalArgumentException {
        log.info("creating video");

        log.debug("saving video entity to repository");
        VideoEntity videoEntity = new VideoEntity(contentId, title);
        videoEntity.setDescription(description);
        this.repository.save(videoEntity);

        return videoEntity.toVideo();
    }

    public Video completeUpload(CompleteUploadCommand cmd) throws IllegalArgumentException {
        if (cmd == null)
            throw new IllegalArgumentException("command cannot be null");

        try {
            log.debug("committing video content");
            this.contentService.commitUpload(cmd.contentId());
        } catch (NoSuchElementException ex) {
            log.error("no video content found for content id '{}'", cmd.contentId());
            throw new IllegalArgumentException("no video content found", ex);
        }

        return createVideo(
                cmd.contentId(),
                cmd.title(),
                cmd.description());
    }

    @Nullable
    public Video getById(String videoId) {
        log.info("getting video by id '{}'", videoId);
        long videoIdAsLong = 0;
        try {
            videoIdAsLong = Long.parseLong(videoId);
        } catch (NumberFormatException ex) {
            log.warn("invalid video id '{}'", videoId);
            return null;
        }

        VideoEntity videoEntity = this.repository.findById(videoIdAsLong).orElse(null);
        if (videoEntity == null) {
            log.info("no video found by id '{}'", videoId);
            return null;
        }
        VideoContentService.DownloadUrl downloadUrl = this.contentService.generateDownloadUrl(videoEntity.getContentId());
        if (downloadUrl == null) {
            log.info("no video content found ");
        }

        return videoEntity.toVideo();
    }

    public boolean deleteById(String videoId) {
        log.info("deleting video by id '{}'", videoId);
        long videoIdAsLong = 0;
        try {
            videoIdAsLong = Long.parseLong(videoId);
        } catch (NumberFormatException ex) {
            log.warn("invalid video id '{}'", videoId);
            return false;
        }

        if (this.repository.findById(videoIdAsLong).isEmpty())
            return false;

        this.repository.deleteById(videoIdAsLong);
        return true;
    }

    public record InitiateUploadResult(
            String contentId,
            String uploadUrl,
            long expiresIn
    ) {
        public InitiateUploadResult {
            if (contentId == null || contentId.isBlank())
                throw new IllegalArgumentException("contentId cannot be null or empty");
            if (uploadUrl == null || uploadUrl.isBlank())
                throw new IllegalArgumentException("uploadUrl cannot be null or empty");
            if (expiresIn <= 0)
                throw new IllegalArgumentException("expiresIn cannot be less than or equal to 0");
        }
    }

    public record CompleteUploadCommand(
            String contentId,
            String title,
            @Nullable String description
    ) {
        public CompleteUploadCommand {
            if (contentId == null || contentId.isBlank())
                throw new IllegalArgumentException("contentId cannot be null or empty");
            if (title == null || title.isBlank())
                throw new IllegalArgumentException("title cannot be null or empty");
            if (title.length() < 3 || title.length() > 100)
                throw new IllegalArgumentException("title must be between 3 and 100 characters");
            if (description != null && description.length() > 500)
                throw new IllegalArgumentException("description must be less than 500 characters");
        }
    }
}
