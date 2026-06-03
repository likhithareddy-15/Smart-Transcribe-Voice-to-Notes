package com.smarttranscribe.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStats {
    private Long totalAudioFiles;
    private Long totalTranscriptions;
    private Long totalNotes;
    private Long totalWordCount;
    private Long starredNotes;
    private Long storageUsedBytes;
    private String storageUsedFormatted;
    private Long processingFiles;
    private Long completedFiles;
    private Long failedFiles;
}
