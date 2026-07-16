package com.resumeanalyzer.repository;

import com.resumeanalyzer.entity.Resume;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResumeRepository extends MongoRepository<Resume, String> {

    List<Resume> findByUserIdOrderByCreatedAtDesc(String userId);

    List<Resume> findByUserIdAndActiveTrueOrderByCreatedAtDesc(String userId);

    Optional<Resume> findByIdAndUserId(String id, String userId);

    Optional<Resume> findTopByUserIdAndActiveTrueOrderByVersionDesc(String userId);

    long countByUserId(String userId);

    long countByActive(boolean active);
}
