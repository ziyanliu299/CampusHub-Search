package com.codes.studentsystem.search.controller;

import com.codes.studentsystem.model.ReindexJob;
import com.codes.studentsystem.repository.ReindexJobRepository;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/search/reindex")
public class ReindexController {

    private final ReindexJobRepository reindexJobRepository;

    public ReindexController(ReindexJobRepository reindexJobRepository) {
        this.reindexJobRepository = reindexJobRepository;
    }

    @PostMapping("/courses")
    public Map<String, Object> reindexCourses(
            @RequestHeader(value = "Idempotency-Key", required = false) String key
    ) {
        String idempotencyKey = (key == null || key.isBlank())
                ? "COURSE_REINDEX_V1:" + LocalDate.now()
                : "COURSE_REINDEX_V1:" + key;

        var existing = reindexJobRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return Map.of(
                    "jobId", existing.get().getId(),
                    "status", existing.get().getStatus(),
                    "deduped", true
            );
        }

        ReindexJob job = new ReindexJob();
        job.setJobType("COURSE_REINDEX_V1");
        job.setStatus("PENDING");
        job.setProgress(0);
        job.setIdempotencyKey(idempotencyKey);

        reindexJobRepository.save(job);

        return Map.of(
                "jobId", job.getId(),
                "status", job.getStatus(),
                "deduped", false
        );
    }

    @GetMapping("/jobs/{id}")
    public ReindexJob getJob(@PathVariable Long id) {
        return reindexJobRepository.findById(id).orElseThrow();
    }
}