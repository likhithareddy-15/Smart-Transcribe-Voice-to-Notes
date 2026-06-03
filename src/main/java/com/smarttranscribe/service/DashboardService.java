package com.smarttranscribe.service;

import com.smarttranscribe.dto.DashboardStats;
import com.smarttranscribe.entity.ActivityLog;
import com.smarttranscribe.entity.User;
import com.smarttranscribe.exception.ResourceNotFoundException;
import com.smarttranscribe.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final AudioFileRepository audioFileRepository;
    private final TranscriptionRepository transcriptionRepository;
    private final NoteRepository noteRepository;
    private final ActivityLogRepository activityLogRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public DashboardStats getStats(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Long userId = user.getId();

        Long totalAudio = audioFileRepository.countByUserId(userId);
        Long totalTranscriptions = transcriptionRepository.countByUserId(userId);
        Long totalNotes = noteRepository.countByUserId(userId);
        Long wordCount = transcriptionRepository.sumWordCountByUserId(userId);
        Long starred = noteRepository.countStarredByUserId(userId);
        Long storage = audioFileRepository.sumFileSizeByUserId(userId);
        Long processing = (long) audioFileRepository
                .findByUser_IdAndStatus(userId, com.smarttranscribe.entity.AudioFile.Status.PROCESSING).size();
        Long completed = (long) audioFileRepository
                .findByUser_IdAndStatus(userId, com.smarttranscribe.entity.AudioFile.Status.COMPLETED).size();
        Long failed = (long) audioFileRepository
                .findByUser_IdAndStatus(userId, com.smarttranscribe.entity.AudioFile.Status.FAILED).size();

        long storageBytes = storage != null ? storage : 0L;
        String storageFormatted = formatSize(storageBytes);

        return DashboardStats.builder()
                .totalAudioFiles(totalAudio)
                .totalTranscriptions(totalTranscriptions)
                .totalNotes(totalNotes)
                .totalWordCount(wordCount != null ? wordCount : 0L)
                .starredNotes(starred)
                .storageUsedBytes(storageBytes)
                .storageUsedFormatted(storageFormatted)
                .processingFiles(processing)
                .completedFiles(completed)
                .failedFiles(failed)
                .build();
    }

    @Transactional(readOnly = true)
    public List<ActivityLog> getRecentActivity(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return activityLogRepository.findTop10ByUser_IdOrderByCreatedAtDesc(user.getId());
    }

    @Transactional
    public void logActivity(User user, String action, String entityType, Long entityId, String description) {
        ActivityLog log = ActivityLog.builder()
                .user(user)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .description(description)
                .build();
        activityLogRepository.save(log);
    }

    private String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024L * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024));
        return String.format("%.1f GB", bytes / (1024.0 * 1024 * 1024));
    }
}
