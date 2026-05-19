package io.github.iamharsimranjeet.vid_harbor.api.video.controller;

import io.github.iamharsimranjeet.vid_harbor.api.dto.ErrorResponse;
import io.github.iamharsimranjeet.vid_harbor.core.video.model.Video;
import io.github.iamharsimranjeet.vid_harbor.core.video.service.VideoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Collections;

@RestController
@RequestMapping("api/video")
public class VideoController {
    private final Logger log = LoggerFactory.getLogger(VideoController.class);
    private final VideoService service;

    public VideoController(VideoService service)  {
        this.service = service;
    }

    @PostMapping("/initiate")
    public ResponseEntity<?> initiateUpload() {
        VideoService.InitiateUploadResult result = this.service.initiateUpload();

        return ResponseEntity.ok(new InitiateUploadResponse(
           result.contentId(),
           result.uploadUrl(),
           result.expiresIn()
        ));
    }

    @PostMapping("/complete")
    public ResponseEntity<?> completeUpload(@RequestBody CompleteUploadRequest request) {
        VideoService.CompleteUploadCommand cmd;
        try {
            cmd = new VideoService.CompleteUploadCommand(
                    request.contentId(),
                    request.title(),
                    request.description()
            );
        } catch (IllegalArgumentException ex) {
            log.error("invalid request arguments", ex);
            return ResponseEntity
                    .badRequest()
                    .body(new ErrorResponse(
                            ex.getMessage(),
                            Collections.emptyList()
                    ));
        }

        Video video;
        try {
            video = this.service.completeUpload(cmd);
        } catch (IllegalArgumentException ex) {
            log.error("invalid request for completion", ex);
            return ResponseEntity
                    .badRequest()
                    .body(new ErrorResponse(
                            ex.getMessage(),
                            Collections.emptyList()
                    ));
        }

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/video/{id}")
                .buildAndExpand(video.getId())
                .toUri();
        return ResponseEntity
                .created(location)
                .body(video);
    }

    @GetMapping("/{videoId}")
    public ResponseEntity<?> getById(@PathVariable String videoId) {
        Video video = this.service.getById(videoId);
        if (video == null) {
            log.info("no video found by id '{}'", videoId);
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(
                            "no video found",
                            Collections.emptyList()
                    ));
        }
        return ResponseEntity
                .ok(video);
    }

    @DeleteMapping("/{videoId}")
    public ResponseEntity<?> deleteById(@PathVariable String videoId) {
        boolean wasFound = this.service.deleteById(videoId);
        if (!wasFound) {
            log.info("no video found by id '{}'", videoId);
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(
                            "no video found",
                            Collections.emptyList()
                    ));
        }
        return ResponseEntity
                .ok()
                .build();
    }

    public record InitiateUploadResponse(
            String contentId,
            String uploadUrl,
            long expiresIn
    ) {}

    public record CompleteUploadRequest(
            String contentId,
            String title,
            String description
    ) {}
}
