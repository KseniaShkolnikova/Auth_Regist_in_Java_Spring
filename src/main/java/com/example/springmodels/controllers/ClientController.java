package com.example.springmodels.controllers;

import com.example.springmodels.models.*;
import com.example.springmodels.repos.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/client")
@PreAuthorize("hasAnyAuthority('CLIENT', 'TRAINER', 'ADMIN')")
public class ClientController {

    @Autowired
    private UserMembershipRepository userMembershipRepository;

    @Autowired
    private MembershipRepository membershipRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WorkoutRepository workoutRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @GetMapping("/memberships")
    public String myMemberships(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        ModelUser client = userRepository.findByUsername(auth.getName());

        List<UserMembershipModel> userMemberships = userMembershipRepository.findByUser(client);

        List<Membership> availableMemberships = membershipRepository.findAll();

        for (UserMembershipModel userMembership : userMemberships) {
            if (userMembership.isActive() && userMembership.getEndDate().isBefore(LocalDate.now())) {
                userMembership.setActive(false);
                userMembershipRepository.save(userMembership);
            }
        }

        model.addAttribute("userMemberships", userMemberships);
        model.addAttribute("availableMemberships", availableMemberships);
        return "client/memberships";
    }

    @PostMapping("/memberships/purchase")
    public String purchaseMembership(@RequestParam Long membershipId,
                                     @RequestParam Integer duration) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            ModelUser client = userRepository.findByUsername(auth.getName());

            Membership membership = membershipRepository.findById(membershipId).orElse(null);
            if (membership == null) {
                return "redirect:/client/memberships?error=type_not_found";
            }

            List<UserMembershipModel> activeMemberships = userMembershipRepository.findByUser(client);
            boolean hasActiveMembership = activeMemberships.stream()
                    .anyMatch(um -> um.isActive() && um.getMembership().getId().equals(membershipId));

            if (hasActiveMembership) {
                return "redirect:/client/memberships?error=already_has_membership";
            }

            Double paidPrice = membership.getBasePrice() * (duration / 30.0);

            UserMembershipModel userMembership = new UserMembershipModel();
            userMembership.setUser(client);
            userMembership.setMembership(membership);
            userMembership.setStartDate(LocalDate.now());
            userMembership.setEndDate(LocalDate.now().plusDays(duration));
            userMembership.setPaidPrice(paidPrice);
            userMembership.setActive(true);

            userMembershipRepository.save(userMembership);
            return "redirect:/client/memberships?purchased=true";

        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/client/memberships?error=server_error";
        }
    }

    @GetMapping("/workouts")
    public String availableWorkouts(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        ModelUser client = userRepository.findByUsername(auth.getName());

        List<Workout> workouts = workoutRepository.findAllByOrderByDateTimeDesc();

        for (Workout workout : workouts) {
            boolean isEnrolled = enrollmentRepository.existsByUserAndWorkoutAndActiveTrue(client, workout);
            long currentParticipants = enrollmentRepository.countByWorkoutAndActiveTrue(workout);

            workout.setCurrentParticipants((int) currentParticipants);
            workout.setCurrentEnrolled(isEnrolled);

            if (workout.getTrainer() != null) {
                workout.getTrainer().getFullName();
            }
        }

        model.addAttribute("workouts", workouts);
        model.addAttribute("currentUser", client);
        return "client/workouts";
    }

    @PostMapping("/workouts/{id}/enroll")
    public String enrollToWorkout(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        ModelUser client = userRepository.findByUsername(auth.getName());

        Workout workout = workoutRepository.findById(id).orElse(null);
        if (workout != null) {
            if (!enrollmentRepository.existsByUserAndWorkoutAndActiveTrue(client, workout)) {
                long currentParticipants = enrollmentRepository.countByWorkoutAndActiveTrue(workout);
                if (currentParticipants < workout.getMaxParticipants()) {
                    ModelEnrollment enrollment = new ModelEnrollment(client, workout);
                    enrollmentRepository.save(enrollment);
                    return "redirect:/client/workouts?enrolled=true";
                } else {
                    return "redirect:/client/workouts?error=full";
                }
            } else {
                return "redirect:/client/workouts?error=already_enrolled";
            }
        }

        return "redirect:/client/workouts?error=not_found";
    }

    @PostMapping("/workouts/{id}/cancel")
    public String cancelEnrollment(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        ModelUser client = userRepository.findByUsername(auth.getName());

        Workout workout = workoutRepository.findById(id).orElse(null);
        if (workout != null) {
            ModelEnrollment enrollment = enrollmentRepository.findByUserAndWorkout(client, workout);
            if (enrollment != null && enrollment.isActive()) {
                enrollment.setActive(false);
                enrollmentRepository.save(enrollment);
                return "redirect:/client/workouts?canceled=true";
            }
        }

        return "redirect:/client/workouts?error=cancel_failed";
    }

    @GetMapping("/enrollments")
    public String myEnrollments(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        ModelUser client = userRepository.findByUsername(auth.getName());

        List<ModelEnrollment> enrollments = enrollmentRepository.findByUserAndActiveTrue(client);
        model.addAttribute("enrollments", enrollments);
        return "client/enrollments";
    }
}