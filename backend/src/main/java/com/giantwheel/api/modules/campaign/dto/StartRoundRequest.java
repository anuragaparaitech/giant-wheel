package com.giantwheel.api.modules.campaign.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public class StartRoundRequest {

    @Min(value = 1, message = "Duration must be at least 1 second")
    @Max(value = 3600, message = "Duration cannot exceed 3600 seconds")
    private Integer durationSeconds = 10;

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }
}
