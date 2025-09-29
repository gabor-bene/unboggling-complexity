package com.unboggling.controller;

import com.unboggling.dto.CleaningRequest;
import com.unboggling.model.CleaningSession;
import com.unboggling.service.CleaningService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cleaning")
public class CleaningController {
    private final CleaningService cleaningService;

    public CleaningController(CleaningService cleaningService) {
        this.cleaningService = cleaningService;
    }

    @PostMapping
    public ResponseEntity<CleaningSession> schedule(@RequestBody CleaningRequest req) {
        CleaningSession s = cleaningService.scheduleCleaning(req.getRoomId(), req.getStart(), req.getEnd(), req.getCleaner());
        return ResponseEntity.ok(s);
    }

    @GetMapping
    public ResponseEntity<List<CleaningSession>> list() {
        return ResponseEntity.ok(cleaningService.listSessions());
    }
}

