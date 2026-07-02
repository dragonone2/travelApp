package com.kang.incident_assistant.repository;

import com.kang.incident_assistant.entity.Entry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EntryRepository extends JpaRepository<Entry, String> {
    List<Entry> findAllByOrderByDateDescCreatedAtDesc();
}
