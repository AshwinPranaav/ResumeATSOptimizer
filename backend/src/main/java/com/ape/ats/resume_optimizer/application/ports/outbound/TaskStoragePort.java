package com.ape.ats.resume_optimizer.application.ports.outbound;

import com.ape.ats.resume_optimizer.infrastructure.outbound.database.entity.ResumeTaskEntity;

import java.util.List;
import java.util.Optional;

public interface TaskStoragePort {
    void saveTask(ResumeTaskEntity task, boolean isGuest);
    Optional<ResumeTaskEntity> getTask(String trackingId, boolean isGuest);
    void deleteTask(String trackingId, boolean isGuest);
    List<ResumeTaskEntity> getHistory(String userId);
}
