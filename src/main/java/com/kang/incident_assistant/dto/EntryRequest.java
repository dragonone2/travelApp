package com.kang.incident_assistant.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class EntryRequest {
    private String date;
    private String title;
    private String place;
    private String mood;
    private String content;
    private String coverPhoto;
    private List<TimelineItemDto> timeline = new ArrayList<>();
}
