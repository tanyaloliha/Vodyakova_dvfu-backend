package app.service;

import app.model.Client;
import app.model.Workout;
import app.repository.ClientRepository;
import app.repository.WorkoutRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import app.dto.ClientResponseDto;
import app.dto.WorkoutResponseDto;

@Service
public class FitnessService {
    private final WorkoutRepository workoutRepository;
    private final ClientRepository clientRepository;

    public FitnessService(WorkoutRepository workoutRepository, ClientRepository clientRepository) {
        this.workoutRepository = workoutRepository;
        this.clientRepository = clientRepository;
    }

    @Transactional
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
        workout.setClients(new HashSet<>());
        if (workout.getCoachName() == null || workout.getCoachName().isBlank()) {
            workout.setCoachName("Не назначен");
        }

        return workoutRepository.save(workout);
    }

    @Transactional(readOnly = true)
    public Workout getWorkout(String id) {
        return workoutRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Workout> getWorkouts(String type, Boolean hasFreeSpots) {
        return workoutRepository.findAll().stream()
                .filter(w -> type == null || type.equalsIgnoreCase(w.getType()))
                .filter(w -> hasFreeSpots == null
                        || (hasFreeSpots && w.getCurrentEnrolled() < w.getMaxCapacity())
                        || (!hasFreeSpots && w.getCurrentEnrolled() >= w.getMaxCapacity()))
                .collect(Collectors.toList());
    }

    @Transactional
    public Workout updateWorkout(String id, Workout updated) {
        if (updated == null) {
            throw new IllegalArgumentException("Тело запроса не может быть null");
        }
        Workout existing = workoutRepository.findById(id).orElse(null);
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

            for (Client c : existing.getClients()) {
                long countOnNewWeek = c.getWorkouts().stream()
                        .filter(w -> !w.getId().equals(id))
                        .filter(w -> w.getDate() != null
                                && !w.getDate().isBefore(newStart) && !w.getDate().isAfter(newEnd))
                        .count();

                if (countOnNewWeek + 1 > c.getMaxWorkoutsPerWeek()) {
                    throw new IllegalStateException("Нельзя перенести тренировку: у клиента " + c.getName() + " будет превышен недельный лимит");
                }
            }
        }

        existing.setName(updated.getName());
        existing.setType(updated.getType());
        existing.setMaxCapacity(updated.getMaxCapacity());
        existing.setDate(updated.getDate());
        if (updated.getCoachName() != null && !updated.getCoachName().isBlank()) {
            existing.setCoachName(updated.getCoachName());
        }
        return workoutRepository.save(existing);
    }
    @Transactional
    public boolean deleteWorkout(String id) {
        Workout w = workoutRepository.findById(id).orElse(null);
        if (w == null) return false;
        if (w.getCurrentEnrolled() > 0) {
            throw new IllegalStateException("Нельзя удалить тренировку, на которую уже записаны клиенты");
        }
        workoutRepository.delete(w);
        return true;
    }

    @Transactional
    public Client createClient(Client client) {
        if (client == null) {
            throw new IllegalArgumentException("Тело запроса не может быть null");
        }
        if (client.getId() == null || client.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("ID клиента не может быть пустым");
        }
        if (client.getName() == null || client.getName().isBlank()) {
            throw new IllegalArgumentException("Имя клиента не может быть пустым");
        }
        if (client.getSubscriptionType() == null || !client.getSubscriptionType().matches("(?i)STANDARD|PREMIUM")) {
            throw new IllegalArgumentException("Тип абонемента должен быть STANDARD или PREMIUM");
        }
        if (clientRepository.existsById(client.getId())) {
            throw new IllegalArgumentException("Клиент с таким ID уже существует");
        }

        client.setWorkouts(new HashSet<>());
        return clientRepository.save(client);
    }


    @Transactional(readOnly = true)
    public Client getClient(String id) {
        return clientRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Client> getClients() {
        return clientRepository.findAll();
    }

    @Transactional
    public Client updateClient(String id, Client updated) {
        if (updated == null) {
            throw new IllegalArgumentException("Тело запроса не может быть null");
        }
        if (updated.getName() == null || updated.getName().isBlank()) {
            throw new IllegalArgumentException("Имя клиента не может быть пустым");
        }
        if (updated.getSubscriptionType() == null || !updated.getSubscriptionType().matches("(?i)STANDARD|PREMIUM")) {
            throw new IllegalArgumentException("Тип абонемента должен быть STANDARD или PREMIUM");
        }
        Client existing = clientRepository.findById(id).orElse(null);
        if (existing == null) return null;

        int newLimit = "PREMIUM".equalsIgnoreCase(updated.getSubscriptionType()) ? 7 : 2;
        LocalDate currentWeekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        Map<LocalDate, Long> workoutsPerWeek = existing.getWorkouts().stream()
                .filter(w -> w.getDate() != null && !w.getDate().isBefore(currentWeekStart))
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


    @Transactional
    public boolean deleteClient(String id) {
        Client c = clientRepository.findById(id).orElse(null);
        if (c == null) return false;
        if (!c.getWorkouts().isEmpty()) {
            throw new IllegalStateException("Нельзя удалить клиента, который записан на тренировки");
        }
        clientRepository.delete(c);
        return true;
    }

    @Transactional
    public void enrollClient(String clientId, String workoutId) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Клиент не найден"));
        Workout workout = workoutRepository.findById(workoutId)
                .orElseThrow(() -> new IllegalArgumentException("Тренировка не найдена"));

        if (workout.getDate().isBefore(LocalDate.now())) {
            throw new IllegalStateException("Нельзя записаться на тренировку, которая уже прошла");
        }
        if (workout.getCurrentEnrolled() >= workout.getMaxCapacity()) {
            throw new IllegalStateException("На тренировку больше нет свободных мест");
        }
        if (client.getWorkouts().contains(workout)) {
            throw new IllegalStateException("Клиент уже записан на эту тренировку");
        }

        LocalDate targetDate = workout.getDate();
        LocalDate startOfWeek = targetDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate endOfWeek = targetDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

        long workoutsThisWeek = client.getWorkouts().stream()
                .filter(w -> w.getDate() != null
                        && !w.getDate().isBefore(startOfWeek) && !w.getDate().isAfter(endOfWeek))
                .count();

        if (workoutsThisWeek >= client.getMaxWorkoutsPerWeek()) {
            throw new IllegalStateException("Превышен лимит тренировок для данного абонемента на эту неделю");
        }

        client.getWorkouts().add(workout);
        workout.getClients().add(client);
        workout.setCurrentEnrolled(workout.getCurrentEnrolled() + 1);

        clientRepository.save(client);
        workoutRepository.save(workout);
    }

    @Transactional
    public void cancelEnrollment(String clientId, String workoutId) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Клиент не найден"));
        Workout workout = workoutRepository.findById(workoutId)
                .orElseThrow(() -> new IllegalArgumentException("Тренировка не найдена"));

        if (!client.getWorkouts().contains(workout)) {
            throw new IllegalStateException("Клиент не записан на эту тренировку");
        }

        client.getWorkouts().remove(workout);
        workout.getClients().remove(client);
        workout.setCurrentEnrolled(workout.getCurrentEnrolled() - 1);

        clientRepository.save(client);
        workoutRepository.save(workout);
    }

    @Transactional
    public void transferEnrollment(String clientId, String fromWorkoutId, String toWorkoutId) {
        cancelEnrollment(clientId, fromWorkoutId);
        enrollClient(clientId, toWorkoutId);
    }

        @Transactional(readOnly = true)
    public WorkoutResponseDto getWorkoutDto(String id) {
        Workout w = workoutRepository.findById(id).orElse(null);
        return w == null ? null : WorkoutResponseDto.from(w);
    }

    @Transactional(readOnly = true)
    public List<WorkoutResponseDto> getWorkoutsDto(String type, Boolean hasFreeSpots) {
        return getWorkouts(type, hasFreeSpots).stream()
                .map(WorkoutResponseDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClientResponseDto getClientDto(String id) {
        Client c = clientRepository.findById(id).orElse(null);
        return c == null ? null : ClientResponseDto.from(c);
    }

    @Transactional(readOnly = true)
    public List<ClientResponseDto> getClientsDto() {
        return getClients().stream()
                .map(ClientResponseDto::from)
                .toList();
    }

    @Transactional
    public WorkoutResponseDto createWorkoutDto(Workout workout) {
        return WorkoutResponseDto.from(createWorkout(workout));
    }

    @Transactional
    public WorkoutResponseDto updateWorkoutDto(String id, Workout updated) {
        Workout res = updateWorkout(id, updated);
        return res == null ? null : WorkoutResponseDto.from(res);
    }

    @Transactional
    public ClientResponseDto createClientDto(Client client) {
        return ClientResponseDto.from(createClient(client));
    }

    @Transactional
    public ClientResponseDto updateClientDto(String id, Client updated) {
        Client res = updateClient(id, updated);
        return res == null ? null : ClientResponseDto.from(res);
    }

}
