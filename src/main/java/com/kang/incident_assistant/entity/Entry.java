package com.kang.incident_assistant.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "entries")
@Getter
@Setter
@NoArgsConstructor
public class Entry {

    @Id
    private String id;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private String title = "";

    @Column(nullable = false)
    private String place = "";

    @Column(nullable = false)
    private String mood = "";

    @Lob
    @Column(nullable = false)
    private String content = "";

    @Column(nullable = false)
    private String coverPhoto = "";

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "entry", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderColumn(name = "sort_order")
    private List<TimelineItem> timeline = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = Instant.now();
    }

    public void setTimeline(List<TimelineItem> items) {
        this.timeline.clear();
        if (items != null) {
            for (TimelineItem item : items) {
                item.setEntry(this);
                this.timeline.add(item);
            }
        }
    }
}
