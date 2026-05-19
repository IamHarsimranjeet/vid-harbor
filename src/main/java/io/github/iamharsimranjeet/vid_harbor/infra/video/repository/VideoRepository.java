package io.github.iamharsimranjeet.vid_harbor.infra.video.repository;

import io.github.iamharsimranjeet.vid_harbor.infra.video.entity.VideoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VideoRepository extends JpaRepository<VideoEntity, Long> {
}
