package com.smarttranscribe.service;

import com.smarttranscribe.dto.NoteDto;
import com.smarttranscribe.entity.*;
import com.smarttranscribe.exception.BadRequestException;
import com.smarttranscribe.exception.ResourceNotFoundException;
import com.smarttranscribe.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NoteService {

    private final NoteRepository noteRepository;
    private final TranscriptionRepository transcriptionRepository;
    private final UserRepository userRepository;
    private final KeywordRepository keywordRepository;

    @Transactional
    public void generateNotes(Long transcriptionId) {
        Transcription transcription = transcriptionRepository.findById(transcriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transcription", transcriptionId));

        String title = transcription.getTitle() != null
                ? transcription.getTitle() : "Lecture Notes";
        String content = transcription.getFormattedText();
        String rawText = transcription.getRawText();
        String summary = generateSummary(rawText);
        String keywords = extractKeywords(rawText);

        Note note = Note.builder()
                .transcription(transcription)
                .user(transcription.getUser())
                .title(title)
                .content(content)
                .summary(summary)
                .keywords(keywords)
                .tags("lecture,notes,transcription")
                .isEdited(false)
                .isStarred(false)
                .build();

        note = noteRepository.save(note);
        saveKeywords(note, keywords);
        log.info("Notes generated for transcription: {}", transcriptionId);
    }

    @Transactional(readOnly = true)
    public List<NoteDto> getUserNotes(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return noteRepository.findByUser_IdOrderByCreatedAtDesc(user.getId())
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public NoteDto getNoteById(Long id, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Note note = noteRepository.findByIdAndUser_Id(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Note", id));
        note.setViewCount(note.getViewCount() + 1);
        noteRepository.save(note);
        return mapToDto(note);
    }

    @Transactional
    public NoteDto updateNote(Long id, String username, NoteDto updateDto) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Note note = noteRepository.findByIdAndUser_Id(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Note", id));

        if (updateDto.getTitle() != null) note.setTitle(updateDto.getTitle());
        if (updateDto.getContent() != null) note.setContent(updateDto.getContent());
        if (updateDto.getSummary() != null) note.setSummary(updateDto.getSummary());
        if (updateDto.getKeywords() != null) note.setKeywords(updateDto.getKeywords());
        if (updateDto.getTags() != null) note.setTags(updateDto.getTags());
        note.setIsEdited(true);

        return mapToDto(noteRepository.save(note));
    }

    @Transactional
    public NoteDto toggleStar(Long id, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Note note = noteRepository.findByIdAndUser_Id(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Note", id));
        note.setIsStarred(!note.getIsStarred());
        return mapToDto(noteRepository.save(note));
    }

    @Transactional
    public void deleteNote(Long id, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Note note = noteRepository.findByIdAndUser_Id(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Note", id));
        noteRepository.delete(note);
    }

    @Transactional(readOnly = true)
    public List<NoteDto> searchNotes(String username, String keyword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return noteRepository.searchByKeyword(user.getId(), keyword)
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<NoteDto> getStarredNotes(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return noteRepository.findByUser_IdAndIsStarredTrue(user.getId())
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    private String generateSummary(String rawText) {
        if (rawText == null || rawText.isEmpty()) return "";
        String[] sentences = rawText.split("(?<=[.!?])\\s+");
        int summaryCount = Math.min(3, sentences.length);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < summaryCount; i++) {
            sb.append(sentences[i].trim()).append(" ");
        }
        return sb.toString().trim();
    }

    private String extractKeywords(String text) {
        if (text == null || text.isEmpty()) return "";
        String[] commonWords = {"the","a","an","is","are","was","were","be","been","being",
                "have","has","had","do","does","did","will","would","could","should","may",
                "might","shall","can","this","that","these","those","for","and","but","or",
                "nor","so","yet","both","either","neither","not","only","own","same","than",
                "too","very","just","because","as","until","while","of","at","by","for","with",
                "about","against","between","into","through","during","to","in","on","off","over"};
        List<String> stopWords = Arrays.asList(commonWords);

        String[] words = text.toLowerCase().replaceAll("[^a-zA-Z\\s]", "").split("\\s+");
        return Arrays.stream(words)
                .filter(w -> w.length() > 4 && !stopWords.contains(w))
                .collect(Collectors.groupingBy(w -> w, Collectors.counting()))
                .entrySet().stream()
                .sorted((e1, e2) -> Long.compare(e2.getValue(), e1.getValue()))
                .limit(10)
                .map(e -> e.getKey())
                .collect(Collectors.joining(", "));
    }

    private void saveKeywords(Note note, String keywordsStr) {
        if (keywordsStr == null || keywordsStr.isEmpty()) return;
        String[] kws = keywordsStr.split(",");
        List<Keyword> keywords = Arrays.stream(kws)
                .map(String::trim)
                .filter(k -> !k.isEmpty())
                .map(k -> Keyword.builder().note(note).keyword(k).frequency(1).build())
                .collect(Collectors.toList());
        keywordRepository.saveAll(keywords);
    }

    public NoteDto mapToDto(Note note) {
        return NoteDto.builder()
                .id(note.getId())
                .transcriptionId(note.getTranscriptionId())
                .userId(note.getUserId())
                .title(note.getTitle())
                .content(note.getContent())
                .summary(note.getSummary())
                .keywords(note.getKeywords())
                .tags(note.getTags())
                .isEdited(note.getIsEdited())
                .isStarred(note.getIsStarred())
                .isPublic(note.getIsPublic())
                .viewCount(note.getViewCount())
                .createdAt(note.getCreatedAt())
                .updatedAt(note.getUpdatedAt())
                .build();
    }
}
