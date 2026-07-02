package com.kang.incident_assistant.service;

import com.kang.incident_assistant.dto.EntryDto;
import com.kang.incident_assistant.dto.EntryRequest;
import com.kang.incident_assistant.dto.TimelineItemDto;
import com.kang.incident_assistant.entity.Entry;
import com.kang.incident_assistant.entity.TimelineItem;
import com.kang.incident_assistant.exception.BadRequestException;
import com.kang.incident_assistant.exception.NotFoundException;
import com.kang.incident_assistant.repository.EntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EntryService {

    private final EntryRepository entryRepository;

    public List<EntryDto> findAll() {
        return entryRepository.findAllByOrderByDateDescCreatedAtDesc()
                .stream()
                .map(EntryDto::from)
                .collect(Collectors.toList());
    }

    public EntryDto findById(String id) {
        return EntryDto.from(getEntryOrThrow(id));
    }

    @Transactional
    public EntryDto create(EntryRequest request) {
        Entry entry = new Entry();
        applyRequest(entry, request);
        Entry saved = entryRepository.save(entry);
        return EntryDto.from(saved);
    }

    @Transactional
    public EntryDto update(String id, EntryRequest request) {
        Entry entry = getEntryOrThrow(id);
        applyRequest(entry, request);
        Entry saved = entryRepository.save(entry);
        return EntryDto.from(saved);
    }

    @Transactional
    public void delete(String id) {
        Entry entry = getEntryOrThrow(id);
        entryRepository.delete(entry);
    }

    private Entry getEntryOrThrow(String id) {
        return entryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("일기를 찾을 수 없습니다."));
    }

    private void applyRequest(Entry entry, EntryRequest request) {
        if (request.getDate() == null || request.getDate().isBlank()) {
            throw new BadRequestException("날짜는 필수입니다.");
        }
        LocalDate date;
        try {
            date = LocalDate.parse(request.getDate());
        } catch (DateTimeParseException e) {
            throw new BadRequestException("날짜 형식이 올바르지 않습니다.");
        }

        entry.setDate(date);
        entry.setTitle(nullToEmpty(request.getTitle()));
        entry.setPlace(nullToEmpty(request.getPlace()));
        entry.setMood(nullToEmpty(request.getMood()));
        entry.setContent(nullToEmpty(request.getContent()));
        entry.setCoverPhoto(nullToEmpty(request.getCoverPhoto()));

        List<TimelineItem> items = request.getTimeline() == null
                ? List.of()
                : request.getTimeline().stream().map(TimelineItemDto::toEntity).collect(Collectors.toList());
        entry.setTimeline(items);
    }

    private String nullToEmpty(String value) {
        return value != null ? value : "";
    }
}
