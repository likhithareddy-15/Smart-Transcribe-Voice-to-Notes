package com.smarttranscribe.repository;

import com.smarttranscribe.entity.Note;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {

    List<Note> findByUser_IdOrderByCreatedAtDesc(Long userId);

    Page<Note> findByUser_Id(Long userId, Pageable pageable);

    Optional<Note> findByIdAndUser_Id(Long id, Long userId);

    Optional<Note> findByTranscription_Id(Long transcriptionId);

    List<Note> findByUser_IdAndIsStarredTrue(Long userId);

    @Query(value = "SELECT * FROM notes n WHERE n.user_id = :userId AND " +
           "(LOWER(n.title) LIKE CONCAT('%', LOWER(:keyword), '%') OR " +
           " LOWER(n.content) LIKE CONCAT('%', LOWER(:keyword), '%') OR " +
           " LOWER(n.keywords) LIKE CONCAT('%', LOWER(:keyword), '%'))", nativeQuery = true)
    List<Note> searchByKeyword(Long userId, String keyword);

    @Query("SELECT COUNT(n) FROM Note n WHERE n.user.id = :userId")
    Long countByUserId(Long userId);

    @Query("SELECT COUNT(n) FROM Note n WHERE n.user.id = :userId AND n.isStarred = true")
    Long countStarredByUserId(Long userId);
}
