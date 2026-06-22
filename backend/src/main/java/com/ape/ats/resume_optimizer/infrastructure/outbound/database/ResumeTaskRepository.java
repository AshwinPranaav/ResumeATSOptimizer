package com.ape.ats.resume_optimizer.infrastructure.outbound.database;

import com.ape.ats.resume_optimizer.infrastructure.outbound.database.entity.ResumeTaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ResumeTaskRepository extends JpaRepository<ResumeTaskEntity, String> {
}
