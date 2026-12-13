package app.controller;

import app.dto.WorkoutResponseDto;
import app.model.Workout;
import app.service.FitnessService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/workouts")
public class WorkoutController {
    private final FitnessService fitnessService;

    public WorkoutController(FitnessService fitnessService) {
        this.fitnessService = fitnessService;
    }

    @GetMapping
    public List<WorkoutResponseDto> getWorkouts(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Boolean hasFreeSpots) {
        return fitnessService.getWorkoutsDto(type, hasFreeSpots);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getWorkout(@PathVariable String id) {
        WorkoutResponseDto workout = fitnessService.getWorkoutDto(id);
        if (workout == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Тренировка не найдена"));
        }
        return ResponseEntity.ok(workout);
    }

    @PostMapping
    public ResponseEntity<WorkoutResponseDto> createWorkout(@Valid @RequestBody Workout workout) {
        WorkoutResponseDto created = fitnessService.createWorkoutDto(workout);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateWorkout(@PathVariable String id, @Valid @RequestBody Workout updated) {
        WorkoutResponseDto result = fitnessService.updateWorkoutDto(id, updated);
        if (result == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Тренировка не найдена"));
        }
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteWorkout(@PathVariable String id) {
        boolean deleted = fitnessService.deleteWorkout(id);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Тренировка не найдена"));
        }
        return ResponseEntity.noContent().build();
    }
}
