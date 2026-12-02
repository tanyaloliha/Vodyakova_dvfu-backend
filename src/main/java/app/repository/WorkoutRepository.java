package app.repository;

import app.model.Workout;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class WorkoutRepository {
    private final Map<String, Workout> workouts = new HashMap<>();

    public Workout save(Workout workout) {
        workouts.put(workout.getId(), workout);
        return workout;
    }

    public Workout findById(String id) {
        return workouts.get(id);
    }

    public List<Workout> findAll() {
        return new ArrayList<>(workouts.values());
    }

    public boolean existsById(String id) {
        return workouts.containsKey(id);
    }

    public boolean deleteById(String id) {
        return workouts.remove(id) != null;
    }
}
