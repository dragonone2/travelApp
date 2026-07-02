package com.kang.incident_assistant.dto;

import lombok.Data;

@Data
public class PhotoAnalysisRequest {
    private String photoUrl;
    private String prompt;
}
