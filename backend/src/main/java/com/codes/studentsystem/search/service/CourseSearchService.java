package com.codes.studentsystem.search.service;

import com.codes.studentsystem.search.document.CourseSearchDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Criteria;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseSearchService {

    private final ElasticsearchOperations operations;

    public CourseSearchService(ElasticsearchOperations operations) {
        this.operations = operations;
    }

    public Page<CourseSearchDocument> search(
            String q,
            String department,
            String term,
            Integer minCredits,
            Integer maxCredits,
            String sort,
            int page,
            int size
    ) {
        Criteria criteria = new Criteria();

        if (q != null && !q.isBlank()) {
            Criteria textCriteria = new Criteria("title").contains(q)
                    .or(new Criteria("description").contains(q))
                    .or(new Criteria("code").contains(q))
                    .or(new Criteria("instructorName").contains(q));
            criteria = criteria.and(textCriteria);
        }

        if (department != null && !department.isBlank()) {
            criteria = criteria.and(new Criteria("department").is(department));
        }

        if (term != null && !term.isBlank()) {
            criteria = criteria.and(new Criteria("term").is(term));
        }

        if (minCredits != null || maxCredits != null) {
            Criteria creditCriteria = new Criteria("credits");
            if (minCredits != null) {
                creditCriteria = creditCriteria.greaterThanEqual(minCredits);
            }
            if (maxCredits != null) {
                creditCriteria = creditCriteria.lessThanEqual(maxCredits);
            }
            criteria = criteria.and(creditCriteria);
        }

        Sort springSort = Sort.unsorted();
        if ("updatedAtDesc".equalsIgnoreCase(sort)) {
            springSort = Sort.by(Sort.Order.desc("updatedAt"));
        }

        PageRequest pageable = PageRequest.of(page, size, springSort);

        CriteriaQuery query = new CriteriaQuery(criteria);
        query.setPageable(pageable);

        SearchHits<CourseSearchDocument> hits = operations.search(query, CourseSearchDocument.class);

        List<CourseSearchDocument> content = hits.getSearchHits()
                .stream()
                .map(SearchHit::getContent)
                .toList();

        return new PageImpl<>(content, pageable, hits.getTotalHits());
    }
}