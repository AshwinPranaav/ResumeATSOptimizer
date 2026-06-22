package com.ape.ats.resume_optimizer.infrastructure.outbound.database.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "optimization_tasks")
@Getter
@Setter
public class ResumeTaskEntity {

    @Id
    private String trackingId;
    
    private String status; // PENDING, COMPLETED, FAILED

    // We store the Base64 file. (In real production, this would be an S3 URL)
    @Column(columnDefinition = "TEXT")
    private String documentBase64;

    private String extension;

    // We store the ATS Report as a JSON string to keep the schema simple
    @Column(columnDefinition = "TEXT")
    private String reportJson;

    // Default constructor for JPA
    public ResumeTaskEntity() {}

    public ResumeTaskEntity(String trackingId, String status) {
        this.trackingId = trackingId;
        this.status = status;
    }
}
