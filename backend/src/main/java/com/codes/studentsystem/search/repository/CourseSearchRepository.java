package com.codes.studentsystem.search.repository;

import com.codes.studentsystem.search.document.CourseSearchDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface CourseSearchRepository extends ElasticsearchRepository<CourseSearchDocument, Long> {
}