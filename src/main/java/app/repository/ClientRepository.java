package app.repository;

import app.model.Client;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, String> {
    @Override
    @EntityGraph(attributePaths = {"workouts"})
    List<Client> findAll();

    @Override
    @EntityGraph(attributePaths = {"workouts"})
    Optional<Client> findById(String id);
}
