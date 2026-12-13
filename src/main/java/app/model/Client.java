package app.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "clients")
public class Client {
    @Id
    private String id;

    @NotBlank(message = "Имя клиента обязательно")
    private String name;

    @NotBlank(message = "Тип абонемента обязателен")
    @Pattern(regexp = "(?i)STANDARD|PREMIUM", message = "Тип абонемента должен быть STANDARD или PREMIUM")
    @Column(name = "subscription_type", nullable = false)
    private String subscriptionType;

    @ManyToMany
    @JoinTable(
            name = "enrollments",
            joinColumns = @JoinColumn(name = "client_id"),
            inverseJoinColumns = @JoinColumn(name = "workout_id")
    )
    private Set<Workout> workouts = new HashSet<>();

    public Client() {}

    public Client(String id, String name, String subscriptionType) {
        this.id = id;
        this.name = name;
        this.subscriptionType = subscriptionType;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSubscriptionType() { return subscriptionType; }
    public void setSubscriptionType(String subscriptionType) { this.subscriptionType = subscriptionType; }
    public Set<Workout> getWorkouts() { return workouts; }
    public void setWorkouts(Set<Workout> workouts) { this.workouts = workouts; }

    public int getMaxWorkoutsPerWeek() {
        return "PREMIUM".equalsIgnoreCase(subscriptionType) ? 7 : 2;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Client client)) return false;
        return Objects.equals(id, client.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
