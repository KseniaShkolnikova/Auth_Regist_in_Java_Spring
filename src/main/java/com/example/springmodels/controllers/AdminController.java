package com.example.springmodels.controllers;

import com.example.springmodels.models.Membership;
import com.example.springmodels.models.ModelUser;
import com.example.springmodels.models.RoleEnum;
import com.example.springmodels.repos.MembershipRepository;
import com.example.springmodels.repos.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasAuthority('ADMIN')")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MembershipRepository membershipRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/users")
    public String userManagement(Model model) {
        Iterable<ModelUser> usersIterable = userRepository.findAll();
        List<ModelUser> users = StreamSupport.stream(usersIterable.spliterator(), false)
                .collect(Collectors.toList());

        model.addAttribute("users", users);
        model.addAttribute("roles", RoleEnum.values());
        return "admin/users";
    }

    @PostMapping("/users/{id}/update")
    public String updateUser(@PathVariable Long id,
                             @RequestParam String username,
                             @RequestParam String fullName,
                             @RequestParam String phone,
                             @RequestParam String email,
                             @RequestParam(name = "roles[]", required = false) String[] roles) {
        ModelUser user = userRepository.findById(id).orElseThrow();
        user.setUsername(username);
        user.setFullName(fullName);
        user.setPhone(phone);
        user.setEmail(email);

        user.getRoles().clear();
        if (roles != null) {
            for (String role : roles) {
                user.getRoles().add(RoleEnum.valueOf(role));
            }
        }

        userRepository.save(user);
        return "redirect:/admin/users?updated=true";
    }

    @GetMapping("/workouts")
    public String workoutManagement(Model model) {
        List<ModelUser> trainers = userRepository.findByRole(RoleEnum.TRAINER);
        model.addAttribute("trainers", trainers);

        Iterable<ModelUser> allUsers = userRepository.findAll();
        List<ModelUser> usersList = StreamSupport.stream(allUsers.spliterator(), false)
                .collect(Collectors.toList());

        long totalUsers = usersList.size();
        long activeTrainers = trainers.size();
        long activeClients = userRepository.findByRole(RoleEnum.CLIENT).size();

        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("activeTrainers", activeTrainers);
        model.addAttribute("activeClients", activeClients);

        return "admin/workouts";
    }

    @GetMapping("/memberships")
    public String membershipManagement(Model model) {
        List<Membership> allMemberships = StreamSupport.stream(membershipRepository.findAll().spliterator(), false)
                .collect(Collectors.toList());

        List<String> membershipTypes = allMemberships.stream()
                .map(Membership::getType)
                .distinct()
                .collect(Collectors.toList());

        model.addAttribute("membershipTypes", membershipTypes);
        model.addAttribute("memberships", allMemberships);
        return "admin/memberships";
    }

    @PostMapping("/memberships/create")
    public String createMembershipType(@RequestParam String type,
                                       @RequestParam Double basePrice,
                                       @RequestParam String description) {
        Membership membership = new Membership();
        membership.setType(type);
        membership.setBasePrice(basePrice);
        membership.setDescription(description);

        membershipRepository.save(membership);
        return "redirect:/admin/memberships?created=true";
    }

    @PostMapping("/memberships/{id}/update")
    public String updateMembership(@PathVariable Long id,
                                   @RequestParam String type,
                                   @RequestParam Double basePrice,
                                   @RequestParam String description) {
        Membership membership = membershipRepository.findById(id).orElse(null);
        if (membership != null) {
            membership.setType(type);
            membership.setBasePrice(basePrice);
            membership.setDescription(description);
            membershipRepository.save(membership);
        }
        return "redirect:/admin/memberships?updated=true";
    }

    @PostMapping("/memberships/{id}/delete")
    public String deleteMembership(@PathVariable Long id) {
        membershipRepository.deleteById(id);
        return "redirect:/admin/memberships?deleted=true";
    }

    @PostMapping("/users/create")
    public String createUser(@RequestParam String username,
                             @RequestParam String password,
                             @RequestParam String fullName,
                             @RequestParam String email,
                             @RequestParam String phone,
                             @RequestParam(name = "roles[]", required = false) String[] roles) {

        if (userRepository.findByUsername(username) != null) {
            return "redirect:/admin/users?error=user_exists";
        }

        ModelUser user = new ModelUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setActive(true);

        user.setRoles(new HashSet<>());
        if (roles != null) {
            for (String role : roles) {
                user.getRoles().add(RoleEnum.valueOf(role));
            }
        } else {
            user.getRoles().add(RoleEnum.CLIENT);
        }

        userRepository.save(user);
        return "redirect:/admin/users?created=true";
    }
}