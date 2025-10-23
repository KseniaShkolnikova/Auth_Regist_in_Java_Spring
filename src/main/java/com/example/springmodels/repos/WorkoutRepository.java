package com.example.springmodels.repos;

import com.example.springmodels.models.Workout;
import com.example.springmodels.models.ModelUser;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WorkoutRepository extends CrudRepository<Workout, Long> {

    @Query("SELECT w FROM Workout w ORDER BY w.dateTime DESC")
    List<Workout> findAllByOrderByDateTimeDesc();

    @Query("SELECT w FROM Workout w WHERE w.trainer = :trainer ORDER BY w.dateTime DESC")
    List<Workout> findByTrainer(@Param("trainer") ModelUser trainer);
    List<Workout> findAll();
}