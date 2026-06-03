package com.smarttranscribe.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimestampDto {
    private Long id;
    private Long transcriptionId;
    private Double startTime;
    private Double endTime;
    private String text;
    private String speaker;
    private Double confidence;
    private String formattedStartTime;
    private String formattedEndTime;
}
