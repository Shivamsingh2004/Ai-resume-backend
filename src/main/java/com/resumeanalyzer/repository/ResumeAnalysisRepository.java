package com.resumeanalyzer.repository;

import com.resumeanalyzer.entity.ResumeAnalysis;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResumeAnalysisRepository extends MongoRepository<ResumeAnalysis, String> {

    Optional<ResumeAnalysis> findByResumeId(String resumeId);

    Optional<ResumeAnalysis> findByIdAndUserId(String id, String userId);

    List<ResumeAnalysis> findByUserIdOrderByCreatedAtDesc(String userId);

    boolean existsByResumeId(String resumeId);
}
