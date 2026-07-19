package com.ape.ats.resume_optimizer.infrastructure.outbound.persistence;

import com.ape.ats.resume_optimizer.application.ports.outbound.TaskStoragePort;
import com.ape.ats.resume_optimizer.infrastructure.outbound.database.ResumeTaskRepository;
import com.ape.ats.resume_optimizer.infrastructure.outbound.database.entity.ResumeTaskEntity;
import org.springframework.data.redis.core.RedisTemplate;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

public class TaskStorageRoutingAdapter implements TaskStoragePort {
    
    private final RedisTemplate<String, ResumeTaskEntity> resumeTaskRedisTemplate;
    private final ResumeTaskRepository resumeTaskRepository;
    
    private static final String CACHE_PREFIX = "cache:resume_task:";

    public TaskStorageRoutingAdapter(RedisTemplate<String, ResumeTaskEntity> resumeTaskRedisTemplate, ResumeTaskRepository resumeTaskRepository) {
        this.resumeTaskRedisTemplate = resumeTaskRedisTemplate;
        this.resumeTaskRepository = resumeTaskRepository;
    }

    @Override
    public void saveTask(ResumeTaskEntity task, boolean isGuest) {
        if (isGuest) {
            String cacheKey = CACHE_PREFIX + task.getTrackingId();
            // Store as immutable structured JSON in Redis with a strict 2-hour TTL expiration
            resumeTaskRedisTemplate.opsForValue().set(cacheKey, task, Duration.ofHours(2));
        } else {
            // Persist securely to PostgreSQL for registered users
            resumeTaskRepository.save(task);
        }
    }

    @Override
    public Optional<ResumeTaskEntity> getTask(String trackingId, boolean isGuest) {
        if (isGuest) {
            String cacheKey = CACHE_PREFIX + trackingId;
            ResumeTaskEntity cachedTask = resumeTaskRedisTemplate.opsForValue().get(cacheKey);
            return Optional.ofNullable(cachedTask);
        } else {
            return resumeTaskRepository.findById(trackingId);
        }
    }

    @Override
    public void deleteTask(String trackingId, boolean isGuest) {
        if (isGuest) {
            String cacheKey = CACHE_PREFIX + trackingId;
            resumeTaskRedisTemplate.delete(cacheKey);
        } else {
            resumeTaskRepository.deleteById(trackingId);
        }
    }

    @Override
    public List<ResumeTaskEntity> getHistory(String userId) {
        if (userId != null && userId.startsWith("guest_")) {
            // Guests strictly have no persistent history
            return List.of();
        }
        // Fetch from Postgres
        return resumeTaskRepository.findByUserIdOrderByTrackingIdDesc(userId);
    }
}
