package io.github.iamharsimranjeet.video_service.infra.repository;

import io.github.iamharsimranjeet.video_service.infra.entity.VideoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VideoRepository extends JpaRepository<VideoEntity, Long> {
}
