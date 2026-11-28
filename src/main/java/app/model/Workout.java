package app.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Workout {
    private String id;

    @NotBlank(message = "Название тренировки обязательно")
    private String name;

    @NotBlank(message = "Тип тренировки обязателен")
    private String type;

    @Min(value = 1, message = "Вместимость тренировки должна быть больше 0")
    private int maxCapacity;

    private int currentEnrolled;

    @NotNull(message = "Дата тренировки обязательна")
    private LocalDate date;

    private List<String> enrolledClientIds = new ArrayList<>();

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
    public List<String> getEnrolledClientIds() { return enrolledClientIds; }
    public void setEnrolledClientIds(List<String> enrolledClientIds) { this.enrolledClientIds = enrolledClientIds; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
}
