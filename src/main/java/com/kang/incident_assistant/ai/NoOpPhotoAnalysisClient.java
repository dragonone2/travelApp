package com.kang.incident_assistant.ai;

import org.springframework.stereotype.Component;

/**
 * 실제 AI(Vision) 연동 전까지 사용하는 스텁 구현.
 * 추후 Claude/OpenAI 등 실제 클라이언트로 교체 시 이 빈만 갈아끼우면 된다.
 */
@Component
public class NoOpPhotoAnalysisClient implements PhotoAnalysisClient {

    @Override
    public String analyze(String base64Image, String mimeType, String prompt) {
        return "AI 사진 분석 기능은 아직 연동되지 않았습니다.";
    }
}
