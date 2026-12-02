package app.service;

import app.model.Client;
import app.model.Workout;
import app.repository.ClientRepository;
import app.repository.WorkoutRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FitnessServiceTest {

    @Mock
    private WorkoutRepository workoutRepository;

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private FitnessService fitnessService;

    @Test
    void createWorkout_Success_ResetsEnrolledState() {
        Workout workout = new Workout("w1", "Yoga", "CARDIO", 10, LocalDate.of(2026, 12, 1));
        workout.setCurrentEnrolled(-50);
        workout.getEnrolledClientIds().add("fakeClient");

        when(workoutRepository.existsById("w1")).thenReturn(false);
        when(workoutRepository.save(any(Workout.class))).thenAnswer(inv -> inv.getArgument(0));

        Workout created = fitnessService.createWorkout(workout);

        assertEquals(0, created.getCurrentEnrolled());
        assertTrue(created.getEnrolledClientIds().isEmpty());
        verify(workoutRepository).save(workout);
    }

    @Test
    void createWorkout_NullOrDuplicate_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> fitnessService.createWorkout(null));

        Workout workout = new Workout("w1", "Yoga", "CARDIO", 10, LocalDate.of(2026, 12, 1));
        when(workoutRepository.existsById("w1")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> fitnessService.createWorkout(workout));
    }

    @Test
    void getWorkouts_FiltersByTypeAndFreeSpots() {
        Workout w1 = new Workout("w1", "Yoga", "CARDIO", 2, LocalDate.of(2026, 12, 1));
        w1.setCurrentEnrolled(1);

        Workout w2 = new Workout("w2", "Boxing", "CARDIO", 1, LocalDate.of(2026, 12, 2));
        w2.setCurrentEnrolled(1);

        Workout w3 = new Workout("w3", "Pilates", "STRENGTH", 5, LocalDate.of(2026, 12, 3));
        w3.setCurrentEnrolled(0);

        when(workoutRepository.findAll()).thenReturn(List.of(w1, w2, w3));

        List<Workout> result = fitnessService.getWorkouts("CARDIO", true);

        assertEquals(1, result.size());
        assertEquals("w1", result.get(0).getId());
    }

    @Test
    void deleteWorkout_WithEnrolledClients_ThrowsException() {
        Workout workout = new Workout("w1", "Yoga", "CARDIO", 5, LocalDate.of(2026, 12, 1));
        workout.setCurrentEnrolled(1);
        when(workoutRepository.findById("w1")).thenReturn(workout);

        assertThrows(IllegalStateException.class, () -> fitnessService.deleteWorkout("w1"));
        verify(workoutRepository, never()).deleteById(any());
    }

    @Test
    void enrollClient_Success_UpdatesStateOfBothResources() {
        Client client = new Client("c1", "Ivan", "STANDARD");
        Workout workout = new Workout("w1", "Yoga", "CARDIO", 2, LocalDate.now().plusDays(1));


        when(clientRepository.findById("c1")).thenReturn(client);
        when(workoutRepository.findById("w1")).thenReturn(workout);

        fitnessService.enrollClient("c1", "w1");

        assertEquals(1, workout.getCurrentEnrolled());
        assertTrue(workout.getEnrolledClientIds().contains("c1"));
        assertTrue(client.getEnrolledWorkoutIds().contains("w1"));
        verify(workoutRepository).save(workout);
        verify(clientRepository).save(client);
    }

    @Test
    void enrollClient_WorkoutFullOrDuplicate_ThrowsException() {
        Client client = new Client("c1", "Ivan", "STANDARD");
        Workout fullWorkout = new Workout("w1", "Yoga", "CARDIO", 1, LocalDate.now().plusDays(1));

        fullWorkout.setCurrentEnrolled(1);

        when(clientRepository.findById("c1")).thenReturn(client);
        when(workoutRepository.findById("w1")).thenReturn(fullWorkout);

        assertThrows(IllegalStateException.class, () -> fitnessService.enrollClient("c1", "w1"));

        fullWorkout.setMaxCapacity(5);
        client.getEnrolledWorkoutIds().add("w1");
        assertThrows(IllegalStateException.class, () -> fitnessService.enrollClient("c1", "w1"));
    }

    @Test
    void enrollClient_WeeklyLimitBoundary_MondayToSunday() {
        Client client = new Client("c1", "Ivan", "STANDARD");
        LocalDate nextMonday = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        Workout w1 = new Workout("w1", "Yoga", "CARDIO", 5, nextMonday);
        Workout w2 = new Workout("w2", "Boxing", "STRENGTH", 5, nextMonday.plusDays(6));
        Workout w3SameWeek = new Workout("w3", "Run", "CARDIO", 5, nextMonday.plusDays(2));
        Workout w4NextWeek = new Workout("w4", "Swim", "CARDIO", 5, nextMonday.plusWeeks(1));


        client.getEnrolledWorkoutIds().addAll(List.of("w1", "w2"));

        when(clientRepository.findById("c1")).thenReturn(client);
        when(workoutRepository.findById("w1")).thenReturn(w1);
        when(workoutRepository.findById("w2")).thenReturn(w2);
        when(workoutRepository.findById("w3")).thenReturn(w3SameWeek);
        when(workoutRepository.findById("w4")).thenReturn(w4NextWeek);

        assertThrows(IllegalStateException.class, () -> fitnessService.enrollClient("c1", "w3"));

        assertDoesNotThrow(() -> fitnessService.enrollClient("c1", "w4"));
        assertEquals(1, w4NextWeek.getCurrentEnrolled());
    }

    @Test
    void cancelEnrollment_Success_DecrementsCountAndRemovesIds() {
        Client client = new Client("c1", "Ivan", "STANDARD");
        client.getEnrolledWorkoutIds().add("w1");

        Workout workout = new Workout("w1", "Yoga", "CARDIO", 5, LocalDate.of(2026, 12, 2));
        workout.setCurrentEnrolled(1);
        workout.getEnrolledClientIds().add("c1");

        when(clientRepository.findById("c1")).thenReturn(client);
        when(workoutRepository.findById("w1")).thenReturn(workout);

        fitnessService.cancelEnrollment("c1", "w1");

        assertEquals(0, workout.getCurrentEnrolled());
        assertFalse(workout.getEnrolledClientIds().contains("c1"));
        assertFalse(client.getEnrolledWorkoutIds().contains("w1"));
    }

    @Test
    void updateClient_DowngradeExceedsWeeklyLimit_ThrowsException() {
        Client existing = new Client("c1", "Petr", "PREMIUM");
        LocalDate nextMonday = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        Workout w1 = new Workout("w1", "W1", "CARDIO", 5, nextMonday);
        Workout w2 = new Workout("w2", "W2", "CARDIO", 5, nextMonday.plusDays(1));
        Workout w3 = new Workout("w3", "W3", "CARDIO", 5, nextMonday.plusDays(2));
;
        existing.getEnrolledWorkoutIds().addAll(List.of("w1", "w2", "w3"));

        when(clientRepository.findById("c1")).thenReturn(existing);
        when(workoutRepository.findById("w1")).thenReturn(w1);
        when(workoutRepository.findById("w2")).thenReturn(w2);
        when(workoutRepository.findById("w3")).thenReturn(w3);

        Client updateRequest = new Client("c1", "Petr", "STANDARD");

        assertThrows(IllegalStateException.class, () -> fitnessService.updateClient("c1", updateRequest));
    }

    @Test
    void updateWorkout_MoveDateExceedsClientWeeklyLimit_ThrowsException() {
        Client client = new Client("c1", "Ivan", "STANDARD");
        Workout w1 = new Workout("w1", "W1", "CARDIO", 5, LocalDate.of(2026, 12, 1));
        Workout w2 = new Workout("w2", "W2", "CARDIO", 5, LocalDate.of(2026, 12, 2));
        Workout w3 = new Workout("w3", "W3", "CARDIO", 5, LocalDate.of(2026, 12, 10));
        w3.getEnrolledClientIds().add("c1");
        client.getEnrolledWorkoutIds().addAll(List.of("w1", "w2", "w3"));

        when(workoutRepository.findById("w3")).thenReturn(w3);
        when(workoutRepository.findById("w1")).thenReturn(w1);
        when(workoutRepository.findById("w2")).thenReturn(w2);
        when(clientRepository.findById("c1")).thenReturn(client);

        Workout movedWorkout = new Workout("w3", "W3", "CARDIO", 5, LocalDate.of(2026, 12, 4));

        assertThrows(IllegalStateException.class, () -> fitnessService.updateWorkout("w3", movedWorkout));
    }
}
