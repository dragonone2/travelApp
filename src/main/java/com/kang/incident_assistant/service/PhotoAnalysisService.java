package com.kang.incident_assistant.service;

import com.kang.incident_assistant.ai.PhotoAnalysisClient;
import com.kang.incident_assistant.dto.PhotoAnalysisRequest;
import com.kang.incident_assistant.dto.PhotoAnalysisResponse;
import com.kang.incident_assistant.exception.BadRequestException;
import com.kang.incident_assistant.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class PhotoAnalysisService {

    private static final String UPLOADS_PREFIX = "/uploads/";
    private static final String DEFAULT_PROMPT = "이 사진에 무엇이 담겨 있는지 한국어로 간단히 설명해줘.";

    private final PhotoAnalysisClient photoAnalysisClient;

    @Value("${app.upload.dir}")
    private String uploadDir;

    public PhotoAnalysisResponse analyze(PhotoAnalysisRequest request) {
        String photoUrl = request.getPhotoUrl();
        if (photoUrl == null || photoUrl.isBlank()) {
            throw new BadRequestException("photoUrl은 필수입니다.");
        }
        if (!photoUrl.startsWith(UPLOADS_PREFIX)) {
            throw new BadRequestException("업로드된 사진의 URL만 분석할 수 있습니다.");
        }

        String filename = Path.of(photoUrl.substring(UPLOADS_PREFIX.length())).getFileName().toString();
        Path file = Path.of(uploadDir).toAbsolutePath().normalize().resolve(filename);
        if (!Files.exists(file)) {
            throw new NotFoundException("사진 파일을 찾을 수 없습니다.");
        }

        String mimeType;
        try {
            mimeType = Files.probeContentType(file);
            byte[] bytes = Files.readAllBytes(file);
            String base64Image = Base64.getEncoder().encodeToString(bytes);

            String prompt = request.getPrompt() != null && !request.getPrompt().isBlank()
                    ? request.getPrompt()
                    : DEFAULT_PROMPT;

            String analysis = photoAnalysisClient.analyze(base64Image, mimeType, prompt);
            return new PhotoAnalysisResponse(photoUrl, analysis);
        } catch (IOException e) {
            throw new BadRequestException("사진 파일을 읽는 중 오류가 발생했습니다.");
        }
    }
}
