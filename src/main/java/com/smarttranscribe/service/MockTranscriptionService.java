package com.smarttranscribe.service;

import com.smarttranscribe.entity.AudioFile;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
@Slf4j
public class MockTranscriptionService {

    private final Random random = new Random();

    public TranscriptionResult transcribe(AudioFile audioFile) {
        log.info("Mock transcribing: {}", audioFile.getOriginalFilename());
        String topic = audioFile.getOriginalFilename()
                .replaceAll("\\.[^.]+$", "").replace("_", " ").replace("-", " ");
        String rawText = buildRawText(topic);
        String formattedText = buildFormattedText(topic);
        List<SegmentResult> segments = buildSegments(rawText);
        int wordCount = rawText.split("\\s+").length;
        double confidence = 85.0 + random.nextDouble() * 14;
        return new TranscriptionResult(rawText, formattedText, segments, wordCount, confidence);
    }

    public TranscriptionResult transcribeByName(String filename) {
        if (filename == null || filename.isBlank()) {
            filename = "audio-file";
        }
        log.info("Mock transcribing: {}", filename);
        String topic = filename.replaceAll("\\.[^.]+$", "").replace("_", " ").replace("-", " ");
        String rawText = buildRawText(topic);
        String formattedText = buildFormattedText(topic);
        List<SegmentResult> segments = buildSegments(rawText);
        int wordCount = rawText.split("\\s+").length;
        double confidence = 85.0 + random.nextDouble() * 14;
        return new TranscriptionResult(rawText, formattedText, segments, wordCount, confidence);
    }

    private String buildRawText(String topic) {
        return "Welcome to today's lecture on " + topic + ". "
             + "We will explore fundamental concepts and advanced topics essential for understanding this subject. "
             + "First let us begin with the introduction. The study of " + topic + " involves key principles. "
             + "These principles form the foundation of all subsequent learning. "
             + "Moving on to the main concepts, the primary concept involves interaction between different components. "
             + "Each component plays a crucial role in the overall functionality of the system. "
             + "The theoretical framework provides a structured approach to problem-solving. "
             + "This includes mathematical models, logical reasoning, and empirical evidence. "
             + "Practical applications are equally important. We examine real-world examples. "
             + "Important keywords: analysis, synthesis, evaluation, application, comprehension, knowledge. "
             + "To summarize: we covered introduction, main concepts, theory, and practical applications. "
             + "Please read chapters 5 through 8 for the next class. Thank you for your attention.";
    }

    private String buildFormattedText(String topic) {
        return "# Lecture Notes: " + topic + "\n\n"
             + "## Overview\nThis lecture covers **" + topic + "**.\n\n"
             + "## Key Topics\n\n"
             + "### 1. Introduction\n- Core principles established\n- Prerequisites reviewed\n\n"
             + "### 2. Main Concepts\n- Primary concept: component interaction\n- Systematic relationships\n\n"
             + "### 3. Theoretical Framework\n- Mathematical models applied\n- Structured problem-solving\n\n"
             + "### 4. Practical Applications\n- Real-world examples examined\n- Case studies reviewed\n\n"
             + "## Key Terms\n`analysis` `synthesis` `evaluation` `application` `comprehension`\n\n"
             + "## Summary\n> Covered: introduction, concepts, theory, and applications.\n\n"
             + "## Homework\n- [ ] Read Chapters 5-8\n- [ ] Complete exercises\n";
    }

    private List<SegmentResult> buildSegments(String rawText) {
        List<SegmentResult> segments = new ArrayList<>();
        String[] sentences = rawText.split("(?<=[.!?])\\s+");
        double currentTime = 0.0;
        for (String sentence : sentences) {
            if (sentence.trim().isEmpty()) continue;
            int words = sentence.split("\\s+").length;
            double duration = words * 0.5 + random.nextDouble() * 0.3;
            segments.add(new SegmentResult(currentTime, currentTime + duration,
                    sentence.trim(), 0.85 + random.nextDouble() * 0.14));
            currentTime += duration + 0.1;
        }
        return segments;
    }

    @Data
    public static class TranscriptionResult {
        private final String rawText;
        private final String formattedText;
        private final List<SegmentResult> segments;
        private final int wordCount;
        private final double confidenceScore;
    }

    @Data
    public static class SegmentResult {
        private final double startTime;
        private final double endTime;
        private final String text;
        private final double confidence;
    }
}
