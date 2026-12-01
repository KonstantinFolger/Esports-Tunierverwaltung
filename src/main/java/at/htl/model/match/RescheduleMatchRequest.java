package at.htl.model.match;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record RescheduleMatchRequest(@NotNull LocalDateTime scheduledAt) {}
