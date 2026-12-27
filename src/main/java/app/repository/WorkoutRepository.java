package app.repository;

import app.model.Workout;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkoutRepository extends JpaRepository<Workout, String> {
    @Override
    @EntityGraph(attributePaths = {"clients"})
    List<Workout> findAll();

    @Override
    @EntityGraph(attributePaths = {"clients", "clients.workouts"})
    Optional<Workout> findById(String id);
}
