package com.ape.ats.resume_optimizer.infrastructure.outbound.database;

import com.ape.ats.resume_optimizer.infrastructure.outbound.database.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, String> {
    Optional<UserEntity> findByEmail(String email);
}
