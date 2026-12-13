package app.service;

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
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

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
    void cleanDb() {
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
        Workout w2Full = fitnessService.createWorkout(new Workout("w2", "Boxing", "STRENGTH", 1, LocalDate.now().plusDays(2)));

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
    void getClients_DoesNotCauseNPlusOneQueries() {
        fitnessService.createWorkout(new Workout("w_bulk", "Crossfit", "STRENGTH", 50, LocalDate.now().plusDays(1)));

        int count = 0;
        while (count != 30) {
            count++;
            fitnessService.createClient(new Client("c_bulk_" + count, "Client " + count, "STANDARD"));
            fitnessService.enrollClient("c_bulk_" + count, "w_bulk");
        }

        Statistics stats = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        stats.clear();

        List<Client> clients = fitnessService.getClients();

        assertEquals(30, clients.size());
        assertEquals(1, stats.getPrepareStatementCount());
    }

}
