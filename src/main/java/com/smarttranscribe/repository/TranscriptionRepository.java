package com.smarttranscribe.repository;

import com.smarttranscribe.entity.Transcription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TranscriptionRepository extends JpaRepository<Transcription, Long> {

    Optional<Transcription> findByAudioFile_Id(Long audioFileId);

    List<Transcription> findByUser_IdOrderByTranscriptionDateDesc(Long userId);

    Page<Transcription> findByUser_Id(Long userId, Pageable pageable);

    Optional<Transcription> findByIdAndUser_Id(Long id, Long userId);

    @Query("SELECT COUNT(t) FROM Transcription t WHERE t.user.id = :userId")
    Long countByUserId(Long userId);

    @Query("SELECT SUM(t.wordCount) FROM Transcription t WHERE t.user.id = :userId")
    Long sumWordCountByUserId(Long userId);

    @Query(value = "SELECT * FROM transcriptions t WHERE t.user_id = :userId AND " +
           "(LOWER(t.title) LIKE CONCAT('%', LOWER(:keyword), '%') OR " +
           " LOWER(t.raw_text) LIKE CONCAT('%', LOWER(:keyword), '%'))", nativeQuery = true)
    List<Transcription> searchByKeyword(Long userId, String keyword);
}
