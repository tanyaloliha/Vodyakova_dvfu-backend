package app.dto;

import java.time.LocalDate;

public record WorkoutSummaryDto(
        String id,
        String name,
        String type,
        LocalDate date,
        String coachName
) {}
