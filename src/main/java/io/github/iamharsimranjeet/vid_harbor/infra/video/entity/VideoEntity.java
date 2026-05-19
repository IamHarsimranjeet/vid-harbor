package io.github.iamharsimranjeet.vid_harbor.infra.video.entity;

import io.github.iamharsimranjeet.vid_harbor.core.video.model.Video;
import jakarta.annotation.Nullable;
import jakarta.persistence.*;

@Entity
@Table(name = "video")
public class VideoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;
    private String contentId;
    private String title;

    @Nullable
    private String description;

    protected VideoEntity() {}

    public VideoEntity(String contentId, String title) {
        this.contentId = contentId;
        this.title = title;
    }

    public static VideoEntity fromVideo(Video video) {
        VideoEntity videoEntity = new VideoEntity(
                video.getContentId(),
                video.getTitle()
        );
        videoEntity.id = Long.parseLong(video.getId());
        videoEntity.description = video.getDescription();
        return videoEntity;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @Nullable
    public String getDescription() {
        return description;
    }

    public void setDescription(@Nullable String description) {
        this.description = description;
    }

    @Nullable
    public String getContentId() {
        return contentId;
    }

    public Video toVideo() {
        Video video = new Video(
                id.toString(),
                contentId,
                title
        );
        video.setDescription(description);
        return video;
    }
}
