package com.audio_transcribe;

import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

@RestController
@RequestMapping("/api/transcribe")
public class TranscriptionController {

    private final TranscriptionModel transcriptionModel;

    public TranscriptionController(TranscriptionModel transcriptionModel) {
        this.transcriptionModel = transcriptionModel;
    }

    @PostMapping
    public ResponseEntity<String> transcribe(
            @RequestParam("file") MultipartFile file) {

        Path tempFile = null;

        try {

            tempFile = Files.createTempFile(
                    "audio-",
                    "-" + file.getOriginalFilename()
            );

            Files.write(tempFile, file.getBytes());

            FileSystemResource audioResource =
                    new FileSystemResource(tempFile.toFile());

            AudioTranscriptionPrompt prompt =
                    new AudioTranscriptionPrompt(audioResource);

            AudioTranscriptionResponse response =
                    transcriptionModel.call(prompt);

            return ResponseEntity.ok(
                    response.getResult().getOutput()
            );

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .internalServerError()
                    .body("Transcription failed: " + e.getMessage());

        } finally {

            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (Exception ignored) {
                }
            }
        }
    }
}