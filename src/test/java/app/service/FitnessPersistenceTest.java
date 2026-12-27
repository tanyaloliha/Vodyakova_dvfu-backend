package app.service;

import app.dto.ClientResponseDto;
import app.dto.WorkoutResponseDto;
import app.model.Client;
import app.model.Workout;
import app.repository.ClientRepository;
import app.repository.WorkoutRepository;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
class FitnessPersistenceTest {

    @Autowired
    private FitnessService fitnessService;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private WorkoutRepository workoutRepository;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @BeforeEach
    void cleanTestDb() {
        transactionTemplate.executeWithoutResult(status -> {
            clientRepository.findAll().forEach(c -> {
                c.getWorkouts().clear();
                clientRepository.save(c);
            });
            clientRepository.deleteAll();
            workoutRepository.deleteAll();
        });
    }

    @Test
    void transferEnrollment_RollsBackCompletely_WhenTargetWorkoutIsFull() {
        Workout w1 = fitnessService.createWorkout(new Workout("w1", "Yoga", "CARDIO", 5, LocalDate.now().plusDays(1)));
        fitnessService.createWorkout(new Workout("w2", "Boxing", "STRENGTH", 1, LocalDate.now().plusDays(2)));

        fitnessService.createClient(new Client("c1", "Ivan", "STANDARD"));
        fitnessService.createClient(new Client("c2", "Petr", "STANDARD"));

        fitnessService.enrollClient("c1", "w1");
        fitnessService.enrollClient("c2", "w2");

        assertThrows(IllegalStateException.class, () -> fitnessService.transferEnrollment("c1", "w1", "w2"));

        Client c1After = fitnessService.getClient("c1");
        Workout w1After = fitnessService.getWorkout("w1");

        assertEquals(1, w1After.getCurrentEnrolled());
        assertTrue(c1After.getWorkouts().contains(w1));
    }

        @Test
    void getClientsDto_DoesNotCauseNPlusOneQueries() {
        fitnessService.createWorkout(new Workout("w_bulk", "Crossfit", "STRENGTH", 50, LocalDate.now().plusDays(1)));

        for (int i = 1; i != 31; i++) {
            fitnessService.createClient(new Client("c_bulk_" + i, "Client " + i, "STANDARD"));
            fitnessService.enrollClient("c_bulk_" + i, "w_bulk");
        }

        Statistics stats = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        stats.clear();

        List<ClientResponseDto> clients = fitnessService.getClientsDto();

        assertEquals(30, clients.size());
        assertTrue(clients.stream().allMatch(c -> c.workouts().size() == 1));
        assertEquals(1, stats.getPrepareStatementCount());
    }

    @Test
    void getWorkoutsDto_DoesNotCauseNPlusOneQueries() {
        fitnessService.createClient(new Client("c_single", "Ivan", "PREMIUM"));

        for (int i = 1; i != 31; i++) {
            fitnessService.createWorkout(new Workout("w_list_" + i, "Workout " + i, "CARDIO", 10, LocalDate.now().plusDays(i)));
            fitnessService.enrollClient("c_single", "w_list_" + i);
        }

        Statistics stats = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        stats.clear();

        List<WorkoutResponseDto> workouts = fitnessService.getWorkoutsDto(null, null);

        assertEquals(30, workouts.size());
        assertTrue(workouts.stream().allMatch(w -> w.clients().size() == 1));
        assertEquals(1, stats.getPrepareStatementCount());
    }
}
