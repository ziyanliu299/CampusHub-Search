package com.codes.studentsystem.repository;

import com.codes.studentsystem.model.ReindexJob;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReindexJobRepository extends JpaRepository<ReindexJob, Long> {
    Optional<ReindexJob> findByIdempotencyKey(String idempotencyKey);
}