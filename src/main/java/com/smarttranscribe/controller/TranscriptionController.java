package com.smarttranscribe.controller;

import com.smarttranscribe.dto.ApiResponse;
import com.smarttranscribe.dto.TranscriptionDto;
import com.smarttranscribe.service.TranscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transcriptions")
@RequiredArgsConstructor
public class TranscriptionController {

    private final TranscriptionService transcriptionService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<TranscriptionDto>>> getMyTranscriptions(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<TranscriptionDto> list = transcriptionService.getUserTranscriptions(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TranscriptionDto>> getTranscription(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        TranscriptionDto dto = transcriptionService.getTranscriptionById(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(dto));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<TranscriptionDto>>> searchTranscriptions(
            @RequestParam String keyword,
            @AuthenticationPrincipal UserDetails userDetails) {
        List<TranscriptionDto> list = transcriptionService.searchTranscriptions(
                userDetails.getUsername(), keyword);
        return ResponseEntity.ok(ApiResponse.success(list));
    }
}
