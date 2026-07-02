package com.kang.incident_assistant.dto;

import com.kang.incident_assistant.entity.TimelineItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TimelineItemDto {

    private String id;
    private String time;
    private String text;
    private String photo;

    public static TimelineItemDto from(TimelineItem item) {
        return new TimelineItemDto(
                item.getId(),
                item.getTime(),
                item.getText(),
                item.getPhoto()
        );
    }

    public TimelineItem toEntity() {
        TimelineItem item = new TimelineItem();
        item.setTime(time != null ? time : "");
        item.setText(text != null ? text : "");
        item.setPhoto(photo != null ? photo : "");
        return item;
    }
}
