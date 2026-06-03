package com.smarttranscribe.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AudioFileDto {
    private Long id;
    private Long userId;
    private String username;
    private String originalFilename;
    private String storedFilename;
    private Long fileSize;
    private String fileFormat;
    private Integer durationSeconds;
    private String language;
    private String status;
    private LocalDateTime uploadDate;
    private LocalDateTime processedDate;
    private Long transcriptionId;

    public String getFileSizeFormatted() {
        if (fileSize == null) return "0 KB";
        if (fileSize < 1024) return fileSize + " B";
        if (fileSize < 1024 * 1024) return String.format("%.1f KB", fileSize / 1024.0);
        if (fileSize < 1024 * 1024 * 1024) return String.format("%.1f MB", fileSize / (1024.0 * 1024));
        return String.format("%.1f GB", fileSize / (1024.0 * 1024 * 1024));
    }

    public String getDurationFormatted() {
        if (durationSeconds == null) return "00:00";
        int mins = durationSeconds / 60;
        int secs = durationSeconds % 60;
        return String.format("%02d:%02d", mins, secs);
    }
}
