package app.dto;

import app.model.Client;
import java.util.List;

public record ClientResponseDto(
        String id,
        String name,
        String subscriptionType,
        List<WorkoutSummaryDto> workouts
) {
    public static ClientResponseDto from(Client client) {
        List<WorkoutSummaryDto> workoutDtos = client.getWorkouts().stream()
                .map(w -> new WorkoutSummaryDto(w.getId(), w.getName(), w.getType(), w.getDate(), w.getCoachName()))
                .toList();
        return new ClientResponseDto(client.getId(), client.getName(), client.getSubscriptionType(), workoutDtos);
    }
}
