package com.example.springmodels.models;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Workout {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;
    private LocalDateTime dateTime;
    private Integer duration;
    private Integer maxParticipants;

    @ManyToOne
    @JoinColumn(name = "trainer_id")
    private ModelUser trainer;

    @Transient
    private Integer currentParticipants;

    @Transient
    private Boolean currentEnrolled;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }

    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }

    public Integer getMaxParticipants() { return maxParticipants; }
    public void setMaxParticipants(Integer maxParticipants) { this.maxParticipants = maxParticipants; }

    public ModelUser getTrainer() { return trainer; }
    public void setTrainer(ModelUser trainer) { this.trainer = trainer; }

    public Integer getCurrentParticipants() { return currentParticipants; }
    public void setCurrentParticipants(Integer currentParticipants) { this.currentParticipants = currentParticipants; }

    public Boolean getCurrentEnrolled() { return currentEnrolled; }
    public void setCurrentEnrolled(Boolean currentEnrolled) { this.currentEnrolled = currentEnrolled; }
}