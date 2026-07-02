package com.kang.incident_assistant.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "timeline_items")
@Getter
@Setter
@NoArgsConstructor
public class TimelineItem {

    @Id
    private String id;

    @Column(nullable = false)
    private String time = "";

    @Lob
    @Column(nullable = false)
    private String text = "";

    @Column(nullable = false)
    private String photo = "";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entry_id")
    private Entry entry;

    @PrePersist
    public void prePersist() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
    }
}
