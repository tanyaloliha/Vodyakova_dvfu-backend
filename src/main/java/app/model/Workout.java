package app.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "workouts")
public class Workout {
    @Id
    private String id;

    @NotBlank(message = "Название тренировки обязательно")
    private String name;

    @NotBlank(message = "Тип тренировки обязателен")
    private String type;

    @Min(value = 1, message = "Вместимость тренировки должна быть больше 0")
    @Column(name = "max_capacity", nullable = false)
    private int maxCapacity;

    @Column(name = "current_enrolled", nullable = false)
    private int currentEnrolled;

    @NotNull(message = "Дата тренировки обязательна")
    @Column(nullable = false)
    private LocalDate date;

    @Column(name = "coach_name", nullable = false)
    private String coachName = "Не назначен";

    @ManyToMany(mappedBy = "workouts")
    private Set<Client> clients = new HashSet<>();

    public Workout() {}

    public Workout(String id, String name, String type, int maxCapacity, LocalDate date) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.maxCapacity = maxCapacity;
        this.date = date;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public int getMaxCapacity() { return maxCapacity; }
    public void setMaxCapacity(int maxCapacity) { this.maxCapacity = maxCapacity; }
    public int getCurrentEnrolled() { return currentEnrolled; }
    public void setCurrentEnrolled(int currentEnrolled) { this.currentEnrolled = currentEnrolled; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public String getCoachName() { return coachName; }
    public void setCoachName(String coachName) { this.coachName = coachName; }
    public Set<Client> getClients() { return clients; }
    public void setClients(Set<Client> clients) { this.clients = clients; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Workout workout)) return false;
        return Objects.equals(id, workout.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
