package com.example.springmodels.controllers;

import com.example.springmodels.models.ModelUser;
import com.example.springmodels.models.RoleEnum;
import com.example.springmodels.models.UserMembershipModel;
import com.example.springmodels.models.Workout;
import com.example.springmodels.repos.UserMembershipRepository;
import com.example.springmodels.repos.UserRepository;
import com.example.springmodels.repos.WorkoutRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Set;

@Controller
public class MainController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WorkoutRepository workoutRepository;

    @Autowired
    private UserMembershipRepository userMembershipRepository;

    @GetMapping("/")
    public String index(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        ModelUser currentUser = userRepository.findByUsername(username);
        Set<RoleEnum> userRoles = currentUser.getRoles();

        model.addAttribute("user", currentUser);
        model.addAttribute("userRoles", userRoles);
        model.addAttribute("workouts", workoutRepository.findAllByOrderByDateTimeDesc());

        if (userRoles.contains(RoleEnum.CLIENT)) {
            model.addAttribute("userMemberships", userMembershipRepository.findByUserAndActiveTrue(currentUser));
        }

        return "index";
    }

    @GetMapping("/profile")
    public String profile(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        ModelUser user = userRepository.findByUsername(username);

        model.addAttribute("user", user);
        model.addAttribute("userRoles", user.getRoles());
        return "profile";
    }
}