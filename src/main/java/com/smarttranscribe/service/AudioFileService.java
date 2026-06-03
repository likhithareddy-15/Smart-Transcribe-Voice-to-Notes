package com.smarttranscribe.service;

import com.smarttranscribe.dto.AudioFileDto;
import com.smarttranscribe.entity.AudioFile;
import com.smarttranscribe.entity.User;
import com.smarttranscribe.exception.BadRequestException;
import com.smarttranscribe.exception.ResourceNotFoundException;
import com.smarttranscribe.repository.AudioFileRepository;
import com.smarttranscribe.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AudioFileService {

    private final AudioFileRepository audioFileRepository;
    private final UserRepository userRepository;
    private final TranscriptionService transcriptionService;

    @Value("${app.upload.audio-dir}")
    private String audioUploadDir;

    @Value("${app.upload.allowed-formats}")
    private String allowedFormats;

    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            "audio/mpeg", "audio/mp3", "audio/wav", "audio/x-wav",
            "audio/mp4", "audio/x-m4a", "audio/aac", "audio/ogg",
            "audio/flac", "audio/x-flac", "video/mp4"
    );

    @Transactional
    public AudioFileDto uploadAudio(MultipartFile file, String username, String language) throws IOException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        validateAudioFile(file);

        String originalFilename = file.getOriginalFilename();
        String extension = FilenameUtils.getExtension(originalFilename).toLowerCase();
        String storedFilename = UUID.randomUUID().toString() + "." + extension;

        Path uploadPath = Paths.get(audioUploadDir);
        Files.createDirectories(uploadPath);

        Path filePath = uploadPath.resolve(storedFilename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        AudioFile audioFile = AudioFile.builder()
                .user(user)
                .originalFilename(originalFilename)
                .storedFilename(storedFilename)
                .filePath(filePath.toString())
                .fileSize(file.getSize())
                .fileFormat(extension)
                .language(language != null ? language : "en")
                .status(AudioFile.Status.UPLOADED)
                .build();

        audioFile = audioFileRepository.save(audioFile);
        log.info("Audio file uploaded: {} by user: {}", originalFilename, username);

        // Trigger async transcription
        transcriptionService.processTranscriptionAsync(audioFile.getId());

        return mapToDto(audioFile);
    }

    private void validateAudioFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new BadRequestException("Invalid file name");
        }

        String extension = FilenameUtils.getExtension(originalFilename).toLowerCase();
        List<String> allowed = Arrays.asList(allowedFormats.split(","));
        if (!allowed.contains(extension)) {
            throw new BadRequestException("Unsupported audio format. Allowed: " + allowedFormats);
        }

        if (file.getSize() > 200 * 1024 * 1024) {
            throw new BadRequestException("File size exceeds maximum limit of 200MB");
        }
    }

    @Transactional(readOnly = true)
    public List<AudioFileDto> getUserAudioFiles(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return audioFileRepository.findByUser_IdOrderByUploadDateDesc(user.getId())
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AudioFileDto getAudioFileById(Long id, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        AudioFile audioFile = audioFileRepository.findByIdAndUser_Id(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Audio file", id));
        return mapToDto(audioFile);
    }

    @Transactional
    public void deleteAudioFile(Long id, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        AudioFile audioFile = audioFileRepository.findByIdAndUser_Id(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Audio file", id));

        // Delete physical file
        try {
            Files.deleteIfExists(Paths.get(audioFile.getFilePath()));
        } catch (IOException e) {
            log.warn("Could not delete physical file: {}", audioFile.getFilePath());
        }

        audioFileRepository.delete(audioFile);
        log.info("Audio file deleted: {} by user: {}", audioFile.getOriginalFilename(), username);
    }

    @Transactional
    public AudioFileDto updateStatus(Long id, AudioFile.Status status) {
        AudioFile audioFile = audioFileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AudioFile", id));
        audioFile.setStatus(status);
        if (status == AudioFile.Status.COMPLETED || status == AudioFile.Status.FAILED) {
            audioFile.setProcessedDate(LocalDateTime.now());
        }
        return mapToDto(audioFileRepository.save(audioFile));
    }

    public AudioFileDto mapToDto(AudioFile audioFile) {
        return AudioFileDto.builder()
                .id(audioFile.getId())
                .userId(audioFile.getUserId())
                .username(audioFile.getUsername())
                .originalFilename(audioFile.getOriginalFilename())
                .storedFilename(audioFile.getStoredFilename())
                .fileSize(audioFile.getFileSize())
                .fileFormat(audioFile.getFileFormat())
                .durationSeconds(audioFile.getDurationSeconds())
                .language(audioFile.getLanguage())
                .status(audioFile.getStatus().name())
                .uploadDate(audioFile.getUploadDate())
                .processedDate(audioFile.getProcessedDate())
                .build();
    }
}
