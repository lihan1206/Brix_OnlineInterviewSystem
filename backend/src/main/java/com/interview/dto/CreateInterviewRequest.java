package com.interview.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CreateInterviewRequest {
    private String title;
    private String description;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    private String type; // VIDEO, VOICE, TEXT
    private Long candidateId;
    
    // Auto pick options
    private boolean autoPick;
    private String pickCategory;
    private String pickDifficulty;
    private Integer pickCount;

    // Manual pick options
    private java.util.List<Long> questionIds;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Long getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(Long candidateId) {
        this.candidateId = candidateId;
    }

    public boolean isAutoPick() {
        return autoPick;
    }

    public void setAutoPick(boolean autoPick) {
        this.autoPick = autoPick;
    }

    public String getPickCategory() {
        return pickCategory;
    }

    public void setPickCategory(String pickCategory) {
        this.pickCategory = pickCategory;
    }

    public String getPickDifficulty() {
        return pickDifficulty;
    }

    public void setPickDifficulty(String pickDifficulty) {
        this.pickDifficulty = pickDifficulty;
    }

    public Integer getPickCount() {
        return pickCount;
    }

    public void setPickCount(Integer pickCount) {
        this.pickCount = pickCount;
    }

    public java.util.List<Long> getQuestionIds() {
        return questionIds;
    }

    public void setQuestionIds(java.util.List<Long> questionIds) {
        this.questionIds = questionIds;
    }
}
