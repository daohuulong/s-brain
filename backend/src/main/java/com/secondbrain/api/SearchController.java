package com.secondbrain.api;

import com.secondbrain.domain.Event;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Query surface for the second brain.
 *
 * <p>Scaffold only: {@code /api/search} returns no results yet. The retrieval path
 * (full-text + semantic + graph) is implemented once the index layer lands —
 * see {@code docs/ARCHITECTURE.md}.
 */
@RestController
public class SearchController {

    @GetMapping("/api/health")
    public String health() {
        return "ok";
    }

    @GetMapping("/api/search")
    public List<Event> search(@RequestParam String q) {
        return List.of();
    }
}
