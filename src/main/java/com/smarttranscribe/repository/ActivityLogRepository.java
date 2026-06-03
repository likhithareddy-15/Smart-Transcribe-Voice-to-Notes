package com.smarttranscribe.repository;

import com.smarttranscribe.entity.ActivityLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

    List<ActivityLog> findByUser_IdOrderByCreatedAtDesc(Long userId);

    Page<ActivityLog> findByUser_Id(Long userId, Pageable pageable);

    List<ActivityLog> findTop10ByUser_IdOrderByCreatedAtDesc(Long userId);
}
