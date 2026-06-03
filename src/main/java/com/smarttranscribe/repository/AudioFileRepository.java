package com.smarttranscribe.repository;

import com.smarttranscribe.entity.AudioFile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AudioFileRepository extends JpaRepository<AudioFile, Long> {

    List<AudioFile> findByUser_IdOrderByUploadDateDesc(Long userId);

    Page<AudioFile> findByUser_Id(Long userId, Pageable pageable);

    Optional<AudioFile> findByIdAndUser_Id(Long id, Long userId);

    List<AudioFile> findByUser_IdAndStatus(Long userId, AudioFile.Status status);

    @Query("SELECT COUNT(a) FROM AudioFile a WHERE a.user.id = :userId")
    Long countByUserId(Long userId);

    @Query("SELECT SUM(a.fileSize) FROM AudioFile a WHERE a.user.id = :userId")
    Long sumFileSizeByUserId(Long userId);

    @Query("SELECT COUNT(a) FROM AudioFile a WHERE a.status = :status")
    Long countByStatus(AudioFile.Status status);
}
