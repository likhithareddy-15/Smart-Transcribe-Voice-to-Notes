package com.smarttranscribe.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smarttranscribe.dto.TranscriptionResultDto;
import com.smarttranscribe.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.BodyPublishers;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AudioTranscriptionService {

    private final MockTranscriptionService mockTranscriptionService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${app.openai.enabled:false}")
    private boolean openaiEnabled;

    @Value("${app.openai.api-key:}")
    private String openaiApiKey;

    @Value("${app.openai.api-url:https://api.openai.com/v1}")
    private String openaiApiUrl;

    @Value("${app.openai.transcription-model:whisper-1}")
    private String openaiTranscriptionModel;

    @Value("${app.openai.gpt-model:gpt-3.5-turbo}")
    private String openaiGptModel;

    @Value("${app.transcription.mock:true}")
    private boolean allowMockTranscription;

    public TranscriptionResultDto transcribeAudio(MultipartFile file, String language) {
        validateAudioFile(file);
        if (openaiEnabled && StringUtils.hasText(openaiApiKey)) {
            try {
                return transcribeWithOpenAI(file, language);
            } catch (Exception ex) {
                log.warn("OpenAI transcription failed, falling back to mock transcription", ex);
            }
        }

        if (allowMockTranscription) {
            return mockTranscribe(file, language);
        }

        throw new BadRequestException("Transcription provider is not configured. Set app.openai.enabled=true and provide a valid API key, or enable mock transcription.");
    }

    private void validateAudioFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please upload an audio file to transcribe.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("audio")) {
            throw new BadRequestException("Unsupported file type. Please upload an audio file such as mp3, wav, m4a, ogg, flac.");
        }
    }

    private TranscriptionResultDto mockTranscribe(MultipartFile file, String language) {
        String filename = file.getOriginalFilename() == null ? file.getName() : file.getOriginalFilename();
        var result = mockTranscriptionService.transcribeByName(filename);
        String text = result.getRawText();
        if (StringUtils.hasText(language) && !language.equalsIgnoreCase("English")) {
            text = "[Mock translation to " + language + "] " + text;
        }
        return TranscriptionResultDto.builder()
                .text(text)
                .language(StringUtils.hasText(language) ? language : "English")
                .build();
    }

    private TranscriptionResultDto transcribeWithOpenAI(MultipartFile file, String language) throws IOException, InterruptedException {
        String boundary = UUID.randomUUID().toString();
        String targetLanguage = StringUtils.hasText(language) ? language : "English";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(openaiApiUrl + "/audio/transcriptions"))
                .header("Authorization", "Bearer " + openaiApiKey)
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(buildMultipartBody(boundary, file, openaiTranscriptionModel, targetLanguage))
                .build();

        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            JsonNode root = objectMapper.readTree(response.body());
            String rawText = root.path("text").asText();
            if (!StringUtils.hasText(rawText)) {
                throw new BadRequestException("OpenAI returned empty transcription output.");
            }

            if (StringUtils.hasText(language) && !language.equalsIgnoreCase("English") && StringUtils.hasText(openaiGptModel)) {
                rawText = translateWithOpenAI(rawText, language);
            }

            return TranscriptionResultDto.builder()
                    .text(rawText)
                    .language(targetLanguage)
                    .build();
        }

        log.warn("OpenAI transcription endpoint returned status {}: {}", response.statusCode(), response.body());
        throw new BadRequestException("Failed to transcribe audio using OpenAI. " + response.body());
    }

    private String translateWithOpenAI(String text, String language) throws IOException, InterruptedException {
        String requestBody = objectMapper.writeValueAsString(
                objectMapper.createObjectNode()
                        .put("model", openaiGptModel)
                        .set("messages", objectMapper.createArrayNode()
                                .add(objectMapper.createObjectNode()
                                        .put("role", "system")
                                        .put("content", "You are a helpful translator."))
                                .add(objectMapper.createObjectNode()
                                        .put("role", "user")
                                        .put("content", "Translate the following text to " + language + ":\n\n" + text))));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(openaiApiUrl + "/chat/completions"))
                .header("Authorization", "Bearer " + openaiApiKey)
                .header("Content-Type", "application/json")
                .POST(BodyPublishers.ofString(requestBody, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            JsonNode root = objectMapper.readTree(response.body());
            return root.path("choices").get(0).path("message").path("content").asText();
        }

        log.warn("OpenAI translation endpoint returned status {}: {}", response.statusCode(), response.body());
        throw new BadRequestException("Failed to translate transcription using OpenAI. " + response.body());
    }

    private HttpRequest.BodyPublisher buildMultipartBody(String boundary, MultipartFile file, String model, String language) throws IOException {
        String lineBreak = "\r\n";
        List<byte[]> parts = new ArrayList<>();
        var charset = StandardCharsets.UTF_8;

        parts.add(("--" + boundary + lineBreak).getBytes(charset));
        parts.add(("Content-Disposition: form-data; name=\"model\"" + lineBreak + lineBreak).getBytes(charset));
        parts.add(model.getBytes(charset));
        parts.add(lineBreak.getBytes(charset));

        if (StringUtils.hasText(language)) {
            parts.add(("--" + boundary + lineBreak).getBytes(charset));
            parts.add(("Content-Disposition: form-data; name=\"language\"" + lineBreak + lineBreak).getBytes(charset));
            parts.add(language.getBytes(charset));
            parts.add(lineBreak.getBytes(charset));
        }

        parts.add(("--" + boundary + lineBreak).getBytes(charset));
        parts.add(("Content-Disposition: form-data; name=\"file\"; filename=\"" + file.getOriginalFilename() + "\"" + lineBreak).getBytes(charset));
        parts.add(("Content-Type: " + (file.getContentType() == null ? "application/octet-stream" : file.getContentType()) + lineBreak + lineBreak).getBytes(charset));
        parts.add(file.getBytes());
        parts.add(lineBreak.getBytes(charset));
        parts.add(("--" + boundary + "--" + lineBreak).getBytes(charset));

        return BodyPublishers.ofByteArrays(parts);
    }
}
