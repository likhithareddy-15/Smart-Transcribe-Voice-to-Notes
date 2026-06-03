package com.smarttranscribe.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoteDto {
    private Long id;
    private Long transcriptionId;
    private Long userId;
    private String title;
    private String content;
    private String summary;
    private String keywords;
    private String tags;
    private Boolean isEdited;
    private Boolean isStarred;
    private Boolean isPublic;
    private Integer viewCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<String> keywordList;
}
