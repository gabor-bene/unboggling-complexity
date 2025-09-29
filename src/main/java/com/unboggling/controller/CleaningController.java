package com.unboggling.controller;

import com.unboggling.dto.CleaningRequest;
import com.unboggling.model.CleaningSession;
import com.unboggling.service.CleaningService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cleaning")
public class CleaningController {

  private final CleaningService cleaningService;

  public CleaningController(CleaningService cleaningService) {
    this.cleaningService = cleaningService;
  }

  @PostMapping
  public ResponseEntity<CleaningSession> schedule(@RequestBody CleaningRequest req) {
    CleaningSession s = cleaningService.scheduleCleaning(req.getRoomId(), req.getStart(),
        req.getEnd(), req.getCleaner());
    return ResponseEntity.ok(s);
  }

  @GetMapping
  public ResponseEntity<List<CleaningSession>> list() {
    return ResponseEntity.ok(cleaningService.listSessions());
  }
}

