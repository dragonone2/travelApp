package com.kang.incident_assistant.dto;

import com.kang.incident_assistant.entity.Entry;
import lombok.Data;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class EntryDto {

    private String id;
    private String date;
    private String title;
    private String place;
    private String mood;
    private String content;
    private String coverPhoto;
    private String createdAt;
    private String updatedAt;
    private List<TimelineItemDto> timeline = new ArrayList<>();

    public static EntryDto from(Entry entry) {
        EntryDto dto = new EntryDto();
        dto.setId(entry.getId());
        dto.setDate(entry.getDate() != null ? entry.getDate().toString() : null);
        dto.setTitle(entry.getTitle());
        dto.setPlace(entry.getPlace());
        dto.setMood(entry.getMood());
        dto.setContent(entry.getContent());
        dto.setCoverPhoto(entry.getCoverPhoto());
        dto.setCreatedAt(entry.getCreatedAt() != null ? DateTimeFormatter.ISO_INSTANT.format(entry.getCreatedAt()) : null);
        dto.setUpdatedAt(entry.getUpdatedAt() != null ? DateTimeFormatter.ISO_INSTANT.format(entry.getUpdatedAt()) : null);
        dto.setTimeline(entry.getTimeline().stream().map(TimelineItemDto::from).collect(Collectors.toList()));
        return dto;
    }
}
