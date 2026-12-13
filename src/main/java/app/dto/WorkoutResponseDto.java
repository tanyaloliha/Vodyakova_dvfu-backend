package app.dto;

import app.model.Workout;
import java.time.LocalDate;
import java.util.List;

public record WorkoutResponseDto(
        String id,
        String name,
        String type,
        int maxCapacity,
        int currentEnrolled,
        LocalDate date,
        String coachName,
        List<ClientSummaryDto> clients
) {
    public static WorkoutResponseDto from(Workout workout) {
        List<ClientSummaryDto> clientDtos = workout.getClients().stream()
                .map(c -> new ClientSummaryDto(c.getId(), c.getName(), c.getSubscriptionType()))
                .toList();
        return new WorkoutResponseDto(
                workout.getId(),
                workout.getName(),
                workout.getType(),
                workout.getMaxCapacity(),
                workout.getCurrentEnrolled(),
                workout.getDate(),
                workout.getCoachName(),
                clientDtos
        );
    }
}
