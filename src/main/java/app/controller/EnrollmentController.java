package app.controller;

import app.service.FitnessService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/enroll")
public class EnrollmentController {
    private final FitnessService fitnessService;

    public EnrollmentController(FitnessService fitnessService) {
        this.fitnessService = fitnessService;
    }

    @PostMapping("/{clientId}/{workoutId}")
    public ResponseEntity<Map<String, String>> enrollClient(
            @PathVariable String clientId,
            @PathVariable String workoutId) {
        fitnessService.enrollClient(clientId, workoutId);
        return ResponseEntity.ok(Map.of("message", "Клиент успешно записан на тренировку"));
    }

    @DeleteMapping("/{clientId}/{workoutId}")
    public ResponseEntity<Map<String, String>> cancelEnrollment(
            @PathVariable String clientId,
            @PathVariable String workoutId) {
        fitnessService.cancelEnrollment(clientId, workoutId);
        return ResponseEntity.ok(Map.of("message", "Запись успешно отменена"));
    }

    @PostMapping("/{clientId}/transfer")
    public ResponseEntity<Map<String, String>> transferEnrollment(
            @PathVariable String clientId,
            @RequestParam String from,
            @RequestParam String to) {
        fitnessService.transferEnrollment(clientId, from, to);
        return ResponseEntity.ok(Map.of("message", "Запись успешно перенесена"));
    }
}
