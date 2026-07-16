package com.resumeanalyzer.repository;

import com.resumeanalyzer.entity.Report;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportRepository extends MongoRepository<Report, String> {

    List<Report> findByUserIdOrderByCreatedAtDesc(String userId);

    List<Report> findByResumeId(String resumeId);
}
