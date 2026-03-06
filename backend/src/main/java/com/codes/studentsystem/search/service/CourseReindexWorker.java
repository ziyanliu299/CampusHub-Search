package com.codes.studentsystem.search.service;

import com.codes.studentsystem.model.ReindexJob;
import com.codes.studentsystem.repository.ReindexJobRepository;
import com.codes.studentsystem.search.repository.CourseSearchRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CourseReindexWorker {

    private final ReindexJobRepository reindexJobRepository;
    private final CourseSearchRepository courseSearchRepository;

    public CourseReindexWorker(ReindexJobRepository reindexJobRepository,
                               CourseSearchRepository courseSearchRepository) {
        this.reindexJobRepository = reindexJobRepository;
        this.courseSearchRepository = courseSearchRepository;
    }

    @Scheduled(fixedDelay = 5000)
    public void poll() {
        var jobOpt = reindexJobRepository.findAll()
                .stream()
                .filter(job -> "PENDING".equals(job.getStatus()))
                .findFirst();

        if (jobOpt.isEmpty()) {
            return;
        }

        ReindexJob job = jobOpt.get();

        try {
            job.setStatus("RUNNING");
            job.setProgress(10);
            reindexJobRepository.save(job);

            
            // 先保留 worker 骨架，证明异步任务链路已打通

            job.setProgress(100);
            job.setStatus("SUCCESS");
            reindexJobRepository.save(job);

        } catch (Exception e) {
            job.setStatus("FAILED");
            job.setErrorMessage(e.getMessage());
            reindexJobRepository.save(job);
        }
    }
}