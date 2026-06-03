package com.smarttranscribe.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "timestamps")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Timestamp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transcription_id", nullable = false)
    @JsonIgnore
    private Transcription transcription;

    @Column(name = "start_time", nullable = false)
    private Double startTime;

    @Column(name = "end_time", nullable = false)
    private Double endTime;

    @Lob
    @Column(name = "text", columnDefinition = "TEXT")
    private String text;

    @Column(name = "speaker", length = 50)
    private String speaker;

    @Column(name = "confidence")
    private Double confidence;

    @Transient
    public String getFormattedStartTime() {
        if (startTime == null) return "00:00";
        int mins = (int)(startTime / 60);
        int secs = (int)(startTime % 60);
        return String.format("%02d:%02d", mins, secs);
    }

    @Transient
    public String getFormattedEndTime() {
        if (endTime == null) return "00:00";
        int mins = (int)(endTime / 60);
        int secs = (int)(endTime % 60);
        return String.format("%02d:%02d", mins, secs);
    }
}
