package com.smarttranscribe.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "keywords")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Keyword {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "note_id", nullable = false)
    @JsonIgnore
    private Note note;

    @Column(name = "keyword", nullable = false, length = 100)
    private String keyword;

    @Column(name = "frequency")
    @Builder.Default
    private Integer frequency = 1;

    @Column(name = "importance_score")
    private Double importanceScore;
}
