package com.smarttranscribe.service;

import com.smarttranscribe.dto.TimestampDto;
import com.smarttranscribe.dto.TranscriptionDto;
import com.smarttranscribe.entity.AudioFile;
import com.smarttranscribe.entity.Timestamp;
import com.smarttranscribe.entity.Transcription;
import com.smarttranscribe.entity.User;
import com.smarttranscribe.exception.ResourceNotFoundException;
import com.smarttranscribe.repository.AudioFileRepository;
import com.smarttranscribe.repository.TimestampRepository;
import com.smarttranscribe.repository.TranscriptionRepository;
import com.smarttranscribe.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TranscriptionService {

    private final TranscriptionRepository transcriptionRepository;
    private final AudioFileRepository audioFileRepository;
    private final TimestampRepository timestampRepository;
    private final UserRepository userRepository;
    private final NoteService noteService;
    private final MockTranscriptionService mockTranscriptionService;

    @Async("transcriptionExecutor")
    @Transactional
    public void processTranscriptionAsync(Long audioFileId) {
        try {
            Thread.sleep(2000); // Simulate processing delay

            AudioFile audioFile = audioFileRepository.findById(audioFileId)
                    .orElseThrow(() -> new ResourceNotFoundException("AudioFile", audioFileId));

            audioFile.setStatus(AudioFile.Status.PROCESSING);
            audioFileRepository.save(audioFile);

            log.info("Starting transcription for audio file: {}", audioFile.getOriginalFilename());

            // Generate mock transcription (replace with real API call)
            MockTranscriptionService.TranscriptionResult result =
                    mockTranscriptionService.transcribe(audioFile);

            Transcription transcription = Transcription.builder()
                    .audioFile(audioFile)
                    .user(audioFile.getUser())
                    .title("Lecture Notes - " + audioFile.getOriginalFilename()
                            .replaceAll("\\.[^.]+$", ""))
                    .rawText(result.getRawText())
                    .formattedText(result.getFormattedText())
                    .language(audioFile.getLanguage())
                    .confidenceScore(result.getConfidenceScore())
                    .wordCount(result.getWordCount())
                    .durationSeconds(audioFile.getDurationSeconds())
                    .build();

            transcription = transcriptionRepository.save(transcription);

            // Save timestamps
            List<Timestamp> timestamps = new ArrayList<>();
            for (MockTranscriptionService.SegmentResult seg : result.getSegments()) {
                Timestamp ts = Timestamp.builder()
                        .transcription(transcription)
                        .startTime(seg.getStartTime())
                        .endTime(seg.getEndTime())
                        .text(seg.getText())
                        .speaker("Speaker 1")
                        .confidence(seg.getConfidence())
                        .build();
                timestamps.add(ts);
            }
            timestampRepository.saveAll(timestamps);

            // Update audio file status
            audioFile.setStatus(AudioFile.Status.COMPLETED);
            audioFile.setProcessedDate(LocalDateTime.now());
            audioFileRepository.save(audioFile);

            // Auto-generate notes
            noteService.generateNotes(transcription.getId());

            log.info("Transcription completed for audio file: {}", audioFile.getOriginalFilename());

        } catch (Exception e) {
            log.error("Transcription failed for audio file ID: {}", audioFileId, e);
            audioFileRepository.findById(audioFileId).ifPresent(af -> {
                af.setStatus(AudioFile.Status.FAILED);
                af.setProcessedDate(LocalDateTime.now());
                audioFileRepository.save(af);
            });
        }
    }

    @Transactional(readOnly = true)
    public List<TranscriptionDto> getUserTranscriptions(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return transcriptionRepository.findByUser_IdOrderByTranscriptionDateDesc(user.getId())
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TranscriptionDto getTranscriptionById(Long id, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Transcription transcription = transcriptionRepository.findByIdAndUser_Id(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Transcription", id));
        TranscriptionDto dto = mapToDto(transcription);

        // Load timestamps
        List<Timestamp> timestamps = timestampRepository
                .findByTranscription_IdOrderByStartTime(id);
        dto.setTimestamps(timestamps.stream().map(this::mapTimestampToDto).collect(Collectors.toList()));
        return dto;
    }

    @Transactional(readOnly = true)
    public List<TranscriptionDto> searchTranscriptions(String username, String keyword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return transcriptionRepository.searchByKeyword(user.getId(), keyword)
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public TranscriptionDto mapToDto(Transcription t) {
        return TranscriptionDto.builder()
                .id(t.getId())
                .audioFileId(t.getAudioFileId())
                .userId(t.getUserId())
                .title(t.getTitle())
                .rawText(t.getRawText())
                .formattedText(t.getFormattedText())
                .language(t.getLanguage())
                .confidenceScore(t.getConfidenceScore())
                .wordCount(t.getWordCount())
                .durationSeconds(t.getDurationSeconds())
                .transcriptionDate(t.getTranscriptionDate())
                .updatedAt(t.getUpdatedAt())
                .build();
    }

    private TimestampDto mapTimestampToDto(Timestamp ts) {
        return TimestampDto.builder()
                .id(ts.getId())
                .startTime(ts.getStartTime())
                .endTime(ts.getEndTime())
                .text(ts.getText())
                .speaker(ts.getSpeaker())
                .confidence(ts.getConfidence())
                .formattedStartTime(ts.getFormattedStartTime())
                .formattedEndTime(ts.getFormattedEndTime())
                .build();
    }
}
