package com.smarttranscribe.controller;

import com.smarttranscribe.dto.ApiResponse;
import com.smarttranscribe.dto.TranscriptionResultDto;
import com.smarttranscribe.service.AudioTranscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AudioTranscriptionController {

    private final AudioTranscriptionService transcriptionService;

    @PostMapping("/transcribe")
    public ResponseEntity<ApiResponse<TranscriptionResultDto>> transcribeAudio(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "language", defaultValue = "English") String language) {

        TranscriptionResultDto result = transcriptionService.transcribeAudio(file, language);
        return ResponseEntity.ok(ApiResponse.success("Transcription completed", result));
    }
}
