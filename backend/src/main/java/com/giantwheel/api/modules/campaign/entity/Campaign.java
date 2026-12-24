package com.giantwheel.api.modules.campaign.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "campaigns")
public class Campaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "target_amount", nullable = false)
    private BigDecimal targetAmount = new BigDecimal("10000");

    @Column(name = "collected_amount", nullable = false)
    private BigDecimal collectedAmount = BigDecimal.ZERO;

    @Column(nullable = false, length = 30)
    private String status = "DRAFT";

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "round_duration_seconds", nullable = false)
    private Integer roundDurationSeconds = 10;

    @Column(name = "round_started_at")
    private LocalDateTime roundStartedAt;

    @Column(name = "round_ends_at")
    private LocalDateTime roundEndsAt;

    @Column(name = "entries_locked", nullable = false)
    private boolean entriesLocked = true;

    public Campaign() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getTargetAmount() {
        return targetAmount;
    }

    public void setTargetAmount(BigDecimal targetAmount) {
        this.targetAmount = targetAmount;
    }

    public BigDecimal getCollectedAmount() {
        return collectedAmount;
    }

    public void setCollectedAmount(BigDecimal collectedAmount) {
        this.collectedAmount = collectedAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Integer getRoundDurationSeconds() {
        return roundDurationSeconds;
    }

    public void setRoundDurationSeconds(Integer roundDurationSeconds) {
        this.roundDurationSeconds = roundDurationSeconds;
    }

    public LocalDateTime getRoundStartedAt() {
        return roundStartedAt;
    }

    public void setRoundStartedAt(LocalDateTime roundStartedAt) {
        this.roundStartedAt = roundStartedAt;
    }

    public LocalDateTime getRoundEndsAt() {
        return roundEndsAt;
    }

    public void setRoundEndsAt(LocalDateTime roundEndsAt) {
        this.roundEndsAt = roundEndsAt;
    }

    public boolean isEntriesLocked() {
        return entriesLocked;
    }

    public void setEntriesLocked(boolean entriesLocked) {
        this.entriesLocked = entriesLocked;
    }
}