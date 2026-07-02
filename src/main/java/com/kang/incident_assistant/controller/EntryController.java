package com.kang.incident_assistant.controller;

import com.kang.incident_assistant.dto.EntryDto;
import com.kang.incident_assistant.dto.EntryRequest;
import com.kang.incident_assistant.dto.PhotoAnalysisRequest;
import com.kang.incident_assistant.dto.PhotoAnalysisResponse;
import com.kang.incident_assistant.service.EntryService;
import com.kang.incident_assistant.service.PhotoAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/entries")
@RequiredArgsConstructor
public class EntryController {

    private final EntryService entryService;
    private final PhotoAnalysisService photoAnalysisService;

    @GetMapping
    public List<EntryDto> findAll() {
        return entryService.findAll();
    }

    @GetMapping("/{id}")
    public EntryDto findById(@PathVariable String id) {
        return entryService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EntryDto create(@RequestBody EntryRequest request) {
        return entryService.create(request);
    }

    @PutMapping("/{id}")
    public EntryDto update(@PathVariable String id, @RequestBody EntryRequest request) {
        return entryService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        entryService.delete(id);
    }

    @PostMapping("/{id}/photo-analysis")
    public PhotoAnalysisResponse analyzePhoto(@PathVariable String id, @RequestBody PhotoAnalysisRequest request) {
        entryService.findById(id);
        return photoAnalysisService.analyze(request);
    }
}
