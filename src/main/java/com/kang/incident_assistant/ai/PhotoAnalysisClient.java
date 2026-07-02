package com.kang.incident_assistant.ai;

public interface PhotoAnalysisClient {

    /**
     * @param base64Image base64로 인코딩된 이미지 바이트
     * @param mimeType     예: image/jpeg, image/png
     * @param prompt       분석 요청 프롬프트 (일기 내용 등 컨텍스트 포함 가능)
     */
    String analyze(String base64Image, String mimeType, String prompt);
}
