package com.smarttranscribe.controller;

import com.smarttranscribe.dto.ApiResponse;
import com.smarttranscribe.dto.AudioFileDto;
import com.smarttranscribe.service.AudioFileService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/audio")
@RequiredArgsConstructor
public class AudioFileController {

    private final AudioFileService audioFileService;

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<AudioFileDto>> uploadAudio(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "language", defaultValue = "en") String language,
            @AuthenticationPrincipal UserDetails userDetails) throws IOException {
        AudioFileDto dto = audioFileService.uploadAudio(file, userDetails.getUsername(), language);
        return ResponseEntity.ok(ApiResponse.success("File uploaded successfully. Processing started.", dto));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AudioFileDto>>> getMyAudioFiles(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<AudioFileDto> files = audioFileService.getUserAudioFiles(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(files));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AudioFileDto>> getAudioFile(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        AudioFileDto dto = audioFileService.getAudioFileById(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAudioFile(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        audioFileService.deleteAudioFile(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Audio file deleted successfully", null));
    }

    @GetMapping("/{id}/stream")
    public ResponseEntity<Resource> streamAudio(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) throws MalformedURLException {
        AudioFileDto dto = audioFileService.getAudioFileById(id, userDetails.getUsername());
        Path filePath = Paths.get(dto.getOriginalFilename());
        Resource resource = new UrlResource(filePath.toUri());

        String contentType = "audio/" + dto.getFileFormat();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + dto.getOriginalFilename() + "\"")
                .body(resource);
    }
}
