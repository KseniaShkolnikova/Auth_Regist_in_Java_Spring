package com.example.springmodels.repos;

import com.example.springmodels.models.ModelEnrollment;
import com.example.springmodels.models.ModelUser;
import com.example.springmodels.models.Workout;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EnrollmentRepository extends CrudRepository<ModelEnrollment, Long> {

    boolean existsByUserAndWorkoutAndActiveTrue(ModelUser user, Workout workout);
    List<ModelEnrollment> findByUserAndActiveTrue(ModelUser user);

    List<ModelEnrollment> findByWorkoutAndActiveTrue(Workout workout);

    @Query("SELECT COUNT(e) FROM ModelEnrollment e WHERE e.workout = :workout AND e.active = true")
    long countByWorkoutAndActiveTrue(@Param("workout") Workout workout);

    ModelEnrollment findByUserAndWorkout(ModelUser user, Workout workout);
}