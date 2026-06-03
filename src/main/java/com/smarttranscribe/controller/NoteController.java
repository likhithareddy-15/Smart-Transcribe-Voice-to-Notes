package com.smarttranscribe.controller;

import com.smarttranscribe.dto.ApiResponse;
import com.smarttranscribe.dto.NoteDto;
import com.smarttranscribe.service.ExportService;
import com.smarttranscribe.service.NoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;
    private final ExportService exportService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<NoteDto>>> getMyNotes(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success(noteService.getUserNotes(userDetails.getUsername())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<NoteDto>> getNote(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success(noteService.getNoteById(id, userDetails.getUsername())));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<NoteDto>> updateNote(
            @PathVariable Long id,
            @RequestBody NoteDto updateDto,
            @AuthenticationPrincipal UserDetails userDetails) {
        NoteDto updated = noteService.updateNote(id, userDetails.getUsername(), updateDto);
        return ResponseEntity.ok(ApiResponse.success("Note updated", updated));
    }

    @PostMapping("/{id}/star")
    public ResponseEntity<ApiResponse<NoteDto>> toggleStar(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        NoteDto note = noteService.toggleStar(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(note));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteNote(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        noteService.deleteNote(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Note deleted", null));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<NoteDto>>> searchNotes(
            @RequestParam String keyword,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success(
                noteService.searchNotes(userDetails.getUsername(), keyword)));
    }

    @GetMapping("/starred")
    public ResponseEntity<ApiResponse<List<NoteDto>>> getStarredNotes(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success(
                noteService.getStarredNotes(userDetails.getUsername())));
    }

    @GetMapping("/{id}/export/txt")
    public ResponseEntity<byte[]> exportAsTxt(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        byte[] data = exportService.exportAsTxt(id, userDetails.getUsername());
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_PLAIN)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"note-" + id + ".txt\"")
                .body(data);
    }

    @GetMapping("/{id}/export/docx")
    public ResponseEntity<byte[]> exportAsDocx(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) throws IOException {
        byte[] data = exportService.exportAsDocx(id, userDetails.getUsername());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"note-" + id + ".docx\"")
                .body(data);
    }

    @GetMapping("/{id}/export/pdf")
    public ResponseEntity<byte[]> exportAsPdf(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        byte[] data = exportService.exportAsPdf(id, userDetails.getUsername());
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"note-" + id + ".pdf\"")
                .body(data);
    }
}
