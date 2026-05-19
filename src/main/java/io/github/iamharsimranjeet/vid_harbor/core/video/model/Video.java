package io.github.iamharsimranjeet.vid_harbor.core.video.model;

import jakarta.annotation.Nullable;

public final class Video {
    private final String id;
    private String contentId;
    private String title;

    @Nullable
    private String description;

    public Video(String id, String contentId, String title) {
        this.id = id;
        this.contentId = contentId;
        this.title = title;
        this.description = null;
    }

    public String getId() {
        return id;
    }

    public String getContentId() { return contentId; }

    public void setContentId(String contentId) {
        this.contentId = contentId;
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
}
