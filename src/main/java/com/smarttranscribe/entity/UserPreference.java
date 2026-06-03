package com.smarttranscribe.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_preferences")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "theme", length = 20)
    @Builder.Default
    private String theme = "dark";

    @Column(name = "default_language", length = 10)
    @Builder.Default
    private String defaultLanguage = "en";

    @Column(name = "auto_summarize")
    @Builder.Default
    private Boolean autoSummarize = true;

    @Column(name = "email_notifications")
    @Builder.Default
    private Boolean emailNotifications = true;

    @Column(name = "notes_format", length = 20)
    @Builder.Default
    private String notesFormat = "structured";
}
