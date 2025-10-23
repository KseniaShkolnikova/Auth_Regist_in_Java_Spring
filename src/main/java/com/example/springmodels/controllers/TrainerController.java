package com.example.springmodels.controllers;

import com.example.springmodels.models.ModelUser;
import com.example.springmodels.models.Workout;
import com.example.springmodels.repos.UserRepository;
import com.example.springmodels.repos.WorkoutRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/trainer")
@PreAuthorize("hasAnyAuthority('TRAINER', 'ADMIN')")
public class TrainerController {

    @Autowired
    private WorkoutRepository workoutRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/schedule")
    public String schedule(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        ModelUser trainer = userRepository.findByUsername(auth.getName());

        List<Workout> trainerWorkouts = workoutRepository.findByTrainer(trainer);
        model.addAttribute("workouts", trainerWorkouts);
        return "trainer/schedule";
    }

    @GetMapping("/workouts")
    public String myWorkouts(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        ModelUser trainer = userRepository.findByUsername(auth.getName());

        List<Workout> trainerWorkouts = workoutRepository.findByTrainer(trainer);
        model.addAttribute("workouts", trainerWorkouts);
        return "trainer/workouts";
    }

    @PostMapping("/workouts/create")
    public String createWorkout(@RequestParam String name,
                                @RequestParam String description,
                                @RequestParam String dateTime,
                                @RequestParam Integer duration) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        ModelUser trainer = userRepository.findByUsername(auth.getName());

        Workout workout = new Workout();
        workout.setName(name);
        workout.setDescription(description);
        workout.setDateTime(LocalDateTime.parse(dateTime));
        workout.setDuration(duration);
        workout.setTrainer(trainer);
        workout.setMaxParticipants(10);

        workoutRepository.save(workout);
        return "redirect:/trainer/workouts";
    }

    @PostMapping("/workouts/{id}/delete")
    public String deleteWorkout(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        ModelUser trainer = userRepository.findByUsername(auth.getName());

        Workout workout = workoutRepository.findById(id).orElse(null);
        if (workout != null && workout.getTrainer().getId().equals(trainer.getId())) {
            workoutRepository.delete(workout);
        }

        return "redirect:/trainer/workouts";
    }

    @GetMapping("/workouts/{id}/edit")
    public String editWorkoutView(@PathVariable Long id, Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        ModelUser trainer = userRepository.findByUsername(auth.getName());

        Workout workout = workoutRepository.findById(id).orElse(null);
        if (workout != null && workout.getTrainer().getId().equals(trainer.getId())) {
            model.addAttribute("workout", workout);
            return "trainer/edit-workout";
        }

        return "redirect:/trainer/workouts";
    }

    @PostMapping("/workouts/{id}/edit")
    public String editWorkout(@PathVariable Long id,
                              @RequestParam String name,
                              @RequestParam String description,
                              @RequestParam String dateTime,
                              @RequestParam Integer duration) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        ModelUser trainer = userRepository.findByUsername(auth.getName());

        Workout workout = workoutRepository.findById(id).orElse(null);
        if (workout != null && workout.getTrainer().getId().equals(trainer.getId())) {
            workout.setName(name);
            workout.setDescription(description);
            workout.setDateTime(LocalDateTime.parse(dateTime));
            workout.setDuration(duration);
            workoutRepository.save(workout);
        }

        return "redirect:/trainer/workouts";
    }
}