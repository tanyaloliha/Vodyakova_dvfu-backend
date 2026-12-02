package app.service;

import app.model.Client;
import app.model.Workout;
import app.repository.ClientRepository;
import app.repository.WorkoutRepository;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class FitnessService {
    private final WorkoutRepository workoutRepository;
    private final ClientRepository clientRepository;

    public FitnessService(WorkoutRepository workoutRepository, ClientRepository clientRepository) {
        this.workoutRepository = workoutRepository;
        this.clientRepository = clientRepository;
    }

    public Workout createWorkout(Workout workout) {
        if (workout == null) {
            throw new IllegalArgumentException("Тело запроса не может быть null");
        }
        if (workout.getId() == null || workout.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("ID тренировки не может быть пустым");
        }
        if (workout.getMaxCapacity() <= 0) {
            throw new IllegalArgumentException("Вместимость тренировки должна быть больше 0");
        }
        if (workout.getDate() == null) {
            throw new IllegalArgumentException("Дата тренировки обязательна");
        }
        if (workoutRepository.existsById(workout.getId())) {
            throw new IllegalArgumentException("Тренировка с таким ID уже существует");
        }

        workout.setCurrentEnrolled(0);
        workout.setEnrolledClientIds(new ArrayList<>());

        return workoutRepository.save(workout);
    }

    public Workout getWorkout(String id) {
        return workoutRepository.findById(id);
    }

    public List<Workout> getWorkouts(String type, Boolean hasFreeSpots) {
        return workoutRepository.findAll().stream()
                .filter(w -> type == null || type.equalsIgnoreCase(w.getType()))
                .filter(w -> hasFreeSpots == null
                        || (hasFreeSpots && w.getCurrentEnrolled() < w.getMaxCapacity())
                        || (!hasFreeSpots && w.getCurrentEnrolled() >= w.getMaxCapacity()))
                .collect(Collectors.toList());
    }

    public Workout updateWorkout(String id, Workout updated) {
        if (updated == null) {
            throw new IllegalArgumentException("Тело запроса не может быть null");
        }
        Workout existing = workoutRepository.findById(id);
        if (existing == null) return null;

        if (updated.getMaxCapacity() <= 0) {
            throw new IllegalArgumentException("Вместимость тренировки должна быть больше 0");
        }
        if (updated.getDate() == null) {
            throw new IllegalArgumentException("Дата тренировки обязательна");
        }
        if (updated.getMaxCapacity() < existing.getCurrentEnrolled()) {
            throw new IllegalStateException("Нельзя уменьшить вместимость ниже количества уже записанных клиентов");
        }

        if (!existing.getDate().equals(updated.getDate())) {
            LocalDate newStart = updated.getDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            LocalDate newEnd = updated.getDate().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

            for (String clientId : existing.getEnrolledClientIds()) {
                Client c = clientRepository.findById(clientId);
                if (c != null) {
                    long countOnNewWeek = c.getEnrolledWorkoutIds().stream()
                            .filter(wId -> !wId.equals(id))
                            .map(workoutRepository::findById)
                            .filter(w -> w != null && w.getDate() != null
                                    && !w.getDate().isBefore(newStart) && !w.getDate().isAfter(newEnd))
                            .count();

                    if (countOnNewWeek + 1 > c.getMaxWorkoutsPerWeek()) {
                        throw new IllegalStateException("Нельзя перенести тренировку: у клиента " + c.getName() + " будет превышен недельный лимит");
                    }
                }
            }
        }

        existing.setName(updated.getName());
        existing.setType(updated.getType());
        existing.setMaxCapacity(updated.getMaxCapacity());
        existing.setDate(updated.getDate());
        return workoutRepository.save(existing);
    }

    public boolean deleteWorkout(String id) {
        Workout w = workoutRepository.findById(id);
        if (w != null && w.getCurrentEnrolled() > 0) {
            throw new IllegalStateException("Нельзя удалить тренировку, на которую уже записаны клиенты");
        }
        return workoutRepository.deleteById(id);
    }

    public Client createClient(Client client) {
        if (client == null) {
            throw new IllegalArgumentException("Тело запроса не может быть null");
        }
        if (client.getId() == null || client.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("ID клиента не может быть пустым");
        }
        if (clientRepository.existsById(client.getId())) {
            throw new IllegalArgumentException("Клиент с таким ID уже существует");
        }

        client.setEnrolledWorkoutIds(new ArrayList<>());

        return clientRepository.save(client);
    }

    public Client getClient(String id) {
        return clientRepository.findById(id);
    }

    public List<Client> getClients() {
        return clientRepository.findAll();
    }

    public Client updateClient(String id, Client updated) {
        if (updated == null) {
            throw new IllegalArgumentException("Тело запроса не может быть null");
        }
        Client existing = clientRepository.findById(id);
        if (existing == null) return null;

        int newLimit = "PREMIUM".equalsIgnoreCase(updated.getSubscriptionType()) ? 7 : 2;
        LocalDate currentWeekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        Map<LocalDate, Long> workoutsPerWeek = existing.getEnrolledWorkoutIds().stream()
                .map(workoutRepository::findById)
                .filter(w -> w != null && w.getDate() != null && !w.getDate().isBefore(currentWeekStart))
                .collect(Collectors.groupingBy(
                        w -> w.getDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)),
                        Collectors.counting()
                ));

        boolean exceedsNewLimit = workoutsPerWeek.values().stream()
                .anyMatch(count -> count > newLimit);

        if (exceedsNewLimit) {
            throw new IllegalStateException("Нельзя изменить тип абонемента: количество уже запланированных тренировок превышает новый недельный лимит");
        }

        existing.setName(updated.getName());
        existing.setSubscriptionType(updated.getSubscriptionType());
        return clientRepository.save(existing);
    }

    public boolean deleteClient(String id) {
        Client c = clientRepository.findById(id);
        if (c != null && !c.getEnrolledWorkoutIds().isEmpty()) {
            throw new IllegalStateException("Нельзя удалить клиента, который записан на тренировки");
        }
        return clientRepository.deleteById(id);
    }

    public void enrollClient(String clientId, String workoutId) {
        Client client = clientRepository.findById(clientId);
        Workout workout = workoutRepository.findById(workoutId);

        if (client == null) throw new IllegalArgumentException("Клиент не найден");
        if (workout == null) throw new IllegalArgumentException("Тренировка не найдена");

        if (workout.getDate().isBefore(LocalDate.now())) {
            throw new IllegalStateException("Нельзя записаться на тренировку, которая уже прошла");
        }

        if (workout.getCurrentEnrolled() >= workout.getMaxCapacity()) {
            throw new IllegalStateException("На тренировку больше нет свободных мест");
        }

        if (client.getEnrolledWorkoutIds().contains(workoutId)) {
            throw new IllegalStateException("Клиент уже записан на эту тренировку");
        }

        LocalDate targetDate = workout.getDate();
        LocalDate startOfWeek = targetDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate endOfWeek = targetDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

        long workoutsThisWeek = client.getEnrolledWorkoutIds().stream()
                .map(workoutRepository::findById)
                .filter(w -> w != null && w.getDate() != null
                        && !w.getDate().isBefore(startOfWeek) && !w.getDate().isAfter(endOfWeek))
                .count();

        if (workoutsThisWeek >= client.getMaxWorkoutsPerWeek()) {
            throw new IllegalStateException("Превышен лимит тренировок для данного абонемента на эту неделю");
        }

        workout.getEnrolledClientIds().add(clientId);
        workout.setCurrentEnrolled(workout.getCurrentEnrolled() + 1);
        client.getEnrolledWorkoutIds().add(workoutId);

        workoutRepository.save(workout);
        clientRepository.save(client);
    }

    public void cancelEnrollment(String clientId, String workoutId) {
        Client client = clientRepository.findById(clientId);
        Workout workout = workoutRepository.findById(workoutId);

        if (client == null || workout == null) {
            throw new IllegalArgumentException("Клиент или тренировка не найдены");
        }
        if (!client.getEnrolledWorkoutIds().contains(workoutId)) {
            throw new IllegalStateException("Клиент не записан на эту тренировку");
        }

        workout.getEnrolledClientIds().remove(clientId);
        workout.setCurrentEnrolled(workout.getCurrentEnrolled() - 1);
        client.getEnrolledWorkoutIds().remove(workoutId);

        workoutRepository.save(workout);
        clientRepository.save(client);
    }
}
