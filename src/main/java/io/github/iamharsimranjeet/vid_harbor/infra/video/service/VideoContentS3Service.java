package io.github.iamharsimranjeet.vid_harbor.infra.video.service;

import jakarta.annotation.Nullable;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.time.Duration;
import java.util.Collections;
import java.util.NoSuchElementException;

@Service
public class VideoContentS3Service implements VideoContentService {
    private static final int UPLOAD_PRESIGN_DURATION = 10;
    private static final int DOWNLOAD_PRESIGN_DURATION = 10;
    private static final String BUCKET_VIDEO_DRAFT = "video-bucket-draft";
    private static final String BUCKET_VIDEO = "video-bucket";
    private static final String RULE_VIDEO_RETENTION = "rule-video-retention";

    private final Logger log = LoggerFactory.getLogger(VideoContentS3Service.class);
    private final S3Client s3Client;
    private final S3Presigner s3Presigner;

    public VideoContentS3Service(S3Client s3Client, S3Presigner s3Presigner) {
        this.s3Client = s3Client;
        this.s3Presigner = s3Presigner;
    }

    @PostConstruct
    public void initialize() {
        if (!videoBucketExist())
            createVideoBucket();
        if (!draftVideoBucketExist())
            createDraftVideoBucket();
    }

    private boolean videoBucketExist() {
        try {
            log.debug("checking if video bucket exist");
            this.s3Client.headBucket(r -> r.bucket(BUCKET_VIDEO));

            log.debug("video bucket exist");
            return true;
        } catch (NoSuchBucketException ex) {
            log.debug("video bucket not found");
            return false;
        }
    }

    private boolean draftVideoBucketExist() {
        try {
            log.debug("checking if draft video bucket exist");
            this.s3Client.headBucket(r -> r.bucket(BUCKET_VIDEO_DRAFT));

            log.debug("draft video bucket exist");
            return true;
        } catch (NoSuchBucketException ex) {
            log.debug("draft video bucket not found");
            return false;
        }
    }

    private void createVideoBucket() {
        log.debug("creating video bucket");
        this.s3Client.createBucket(b -> b.bucket(BUCKET_VIDEO));
    }

    private void createDraftVideoBucket() {
        log.debug("creating draft video bucket");
        this.s3Client.createBucket(b -> b.bucket(BUCKET_VIDEO_DRAFT));

        try {
            log.debug("setting bucket life-cycle rules");
            LifecycleRule videoRetentionRule = LifecycleRule.builder()
                    .id(RULE_VIDEO_RETENTION)
                    .filter(f -> f.prefix(""))
                    .expiration(e -> e.days(1))
                    .status(ExpirationStatus.ENABLED)
                    .build();
            PutBucketLifecycleConfigurationRequest request = PutBucketLifecycleConfigurationRequest.builder()
                    .bucket(BUCKET_VIDEO_DRAFT)
                    .lifecycleConfiguration(c -> c.rules(Collections.singletonList(videoRetentionRule)))
                    .build();
            this.s3Client.putBucketLifecycleConfiguration(request);
        } catch (Exception updateLifeCycleEx){
            log.error("failed to update draft video bucket life-cycle configuration", updateLifeCycleEx);
            try {
                log.debug("rolling back draft video bucket creation");
                deleteDraftVideoBucket();
            } catch (Exception rollbackEx){
                log.error("failed to delete misconfigured draft video bucket, may still exist with invalid configuration", rollbackEx);
                throw rollbackEx;
            }
            throw updateLifeCycleEx;
        }
    }

    private void deleteDraftVideoBucket() {
        log.debug("deleting draft video bucket");
        this.s3Client.deleteBucket(b -> b.bucket(BUCKET_VIDEO_DRAFT));
    }

    @Override
    public UploadUrl generateUploadUrl(String key) {
        log.debug("generating presign-put-object url");

        PutObjectPresignRequest request = PutObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(UPLOAD_PRESIGN_DURATION))
                .putObjectRequest(PutObjectRequest.builder()
                        .bucket(BUCKET_VIDEO_DRAFT)
                        .key(key)
                        .build())
                .build();

        String url = this.s3Presigner.presignPutObject(request)
                .url()
                .toString();

        return new UploadUrl(
                key,
                url,
                Duration.ofMinutes(UPLOAD_PRESIGN_DURATION).getSeconds()
        );
    }

    @Override
    public ContentMetadata fetchDraftMetadata(String key) {
        log.debug("fetching metadata of draft video");

        HeadObjectRequest request = HeadObjectRequest.builder()
                .bucket(BUCKET_VIDEO_DRAFT)
                .key(key)
                .build();
        HeadObjectResponse response = this.s3Client.headObject(request);

        return new ContentMetadata(
                key,
                response.contentType(),
                response.contentLength()
        );
    }

    @Override
    public void commitUpload(String key) throws NoSuchElementException {
        log.debug("copying video from draft to permanent bucket");

        CopyObjectRequest request = CopyObjectRequest.builder()
                .sourceBucket(BUCKET_VIDEO_DRAFT)
                .sourceKey(key)
                .destinationBucket(BUCKET_VIDEO)
                .destinationKey(key)
                .build();
        try {
            this.s3Client.copyObject(request);
        } catch (NoSuchKeyException ex) {
            log.error("specified key does not exist if draft bucket", ex);
            throw new NoSuchElementException("video content does not exist");
        }

        try {
            log.debug("deleting video from draft bucket");
            this.s3Client.deleteObject(b -> b.bucket(BUCKET_VIDEO_DRAFT).key(key));
        } catch (Exception ex) {
            log.warn("failed to delete video from draft bucket");
        }
    }

    @Override
    @Nullable
    public DownloadUrl generateDownloadUrl(String key) {
        if (!videoExist(key))
            return null;

        log.debug("generating presign get object url");

        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(BUCKET_VIDEO)
                .key(key)
                .build();
        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(DOWNLOAD_PRESIGN_DURATION))
                .getObjectRequest(getObjectRequest)
                .build();

        String url = s3Presigner.presignGetObject(presignRequest).url().toString();
        return new DownloadUrl(
                key,
                url,
                Duration.ofMinutes(DOWNLOAD_PRESIGN_DURATION).getSeconds()
        );
    }

    private boolean videoExist(String key) {
        try {
            log.debug("checking if video exist");
            this.s3Client.headObject(b -> b.bucket(BUCKET_VIDEO).key(key));

            log.debug("video exist");
            return true;
        } catch (NoSuchKeyException ex) {
            return false;
        }
    }
}
