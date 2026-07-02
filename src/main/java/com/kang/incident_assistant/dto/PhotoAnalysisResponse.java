package com.kang.incident_assistant.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PhotoAnalysisResponse {
    private String photoUrl;
    private String analysis;
}
