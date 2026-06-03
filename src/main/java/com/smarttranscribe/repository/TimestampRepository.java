package com.smarttranscribe.repository;

import com.smarttranscribe.entity.Timestamp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TimestampRepository extends JpaRepository<Timestamp, Long> {
    List<Timestamp> findByTranscription_IdOrderByStartTime(Long transcriptionId);
    void deleteByTranscription_Id(Long transcriptionId);
}
