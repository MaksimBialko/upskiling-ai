package com.upskilling.ai.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "behavior_logs")
public class BehaviorLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "behavior_request", nullable = false, columnDefinition = "TEXT")
    private String behaviorRequest;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String recommendation;

    @Column(nullable = false)
    private Instant day;

    @Column(columnDefinition = "TEXT")
    private String notes;

    protected BehaviorLog() {
    }

    public BehaviorLog(Student student, String behaviorRequest, String recommendation, String notes) {
        this.student = student;
        this.behaviorRequest = behaviorRequest;
        this.recommendation = recommendation;
        this.notes = notes;
    }

    @PrePersist
    void setDayIfMissing() {
        if (day == null) {
            day = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Student getStudent() {
        return student;
    }

    public String getBehaviorRequest() {
        return behaviorRequest;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public Instant getDay() {
        return day;
    }

    public void setDay(Instant day) {
        this.day = day;
    }

    public String getNotes() {
        return notes;
    }
}
