package com.example.springmodels.models;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "enrollments")
public class ModelEnrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private ModelUser user;

    @ManyToOne
    @JoinColumn(name = "workout_id")
    private Workout workout;

    private LocalDateTime enrolledAt;
    private boolean active;

    public ModelEnrollment() {}

    public ModelEnrollment(ModelUser user, Workout workout) {
        this.user = user;
        this.workout = workout;
        this.enrolledAt = LocalDateTime.now();
        this.active = true;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ModelUser getUser() { return user; }
    public void setUser(ModelUser user) { this.user = user; }

    public Workout getWorkout() { return workout; }
    public void setWorkout(Workout workout) { this.workout = workout; }

    public LocalDateTime getEnrolledAt() { return enrolledAt; }
    public void setEnrolledAt(LocalDateTime enrolledAt) { this.enrolledAt = enrolledAt; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}