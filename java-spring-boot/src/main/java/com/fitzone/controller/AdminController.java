package com.fitzone.controller;

import com.fitzone.dto.AdminMemberFormRequest;
import com.fitzone.dto.MembershipPlanRequest;
import com.fitzone.dto.TrainerFormRequest;
import com.fitzone.model.Member;
import com.fitzone.model.MembershipPlan;
import com.fitzone.model.Trainer;
import com.fitzone.security.FitZoneUserDetails;
import com.fitzone.service.*;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final DashboardService dashboardService;
    private final UserService userService;
    private final TrainerService trainerService;
    private final MembershipService membershipService;
    private final WorkoutService workoutService;

    public AdminController(DashboardService dashboardService,
                           UserService userService,
                           TrainerService trainerService,
                           MembershipService membershipService,
                           WorkoutService workoutService) {
        this.dashboardService = dashboardService;
        this.userService = userService;
        this.trainerService = trainerService;
        this.membershipService = membershipService;
        this.workoutService = workoutService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal FitZoneUserDetails principal, Model model) {
        model.addAttribute("admin", principal.getUser());
        model.addAttribute("dashboardType", principal.getUser().getDashboardType());
        model.addAllAttributes(dashboardService.getAdminDashboardStats());
        return "admin/dashboard";
    }

    // --- Members Management ---

    @GetMapping("/members")
    public String members(@RequestParam(value = "editId", required = false) Long editId, Model model) {
        AdminMemberFormRequest form = new AdminMemberFormRequest();
        if (editId != null) {
            Member existing = userService.findMemberById(editId);
            form.setId(existing.getId());
            form.setFullName(existing.getFullName());
            form.setEmail(existing.getEmail());
            form.setPhone(existing.getPhone());
            form.setEmergencyContact(existing.getEmergencyContact());
            form.setActive(existing.isActive());
        }
        model.addAttribute("memberForm", form);
        model.addAttribute("members", userService.findAllMembers());
        return "admin/members";
    }

    @PostMapping("/members/save")
    public String saveMember(@Valid @ModelAttribute("memberForm") AdminMemberFormRequest request,
                             BindingResult result,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("members", userService.findAllMembers());
            return "admin/members";
        }
        try {
            userService.saveMemberByAdmin(request);
            redirectAttributes.addFlashAttribute("successMessage",
                    request.getId() != null ? "Member updated." : "New member added.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/members";
    }

    @PostMapping("/members/delete/{id}")
    public String deleteMember(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        userService.deleteMemberById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Member deleted.");
        return "redirect:/admin/members";
    }

    // --- Trainers Management ---

    @GetMapping("/trainers")
    public String trainers(@RequestParam(value = "editId", required = false) Long editId, Model model) {
        TrainerFormRequest form = new TrainerFormRequest();
        if (editId != null) {
            Trainer existing = trainerService.getTrainerById(editId);
            form.setId(existing.getId());
            form.setFullName(existing.getFullName());
            form.setEmail(existing.getEmail());
            form.setPhone(existing.getPhone());
            form.setSpecialization(existing.getSpecialization());
            form.setExperienceYears(existing.getExperienceYears());
            form.setProfileImageUrl(existing.getProfileImageUrl());
            form.setBio(existing.getBio());
            form.setActive(existing.isActive());
        }
        model.addAttribute("trainerForm", form);
        model.addAttribute("trainers", trainerService.getAllTrainers());
        return "admin/trainers";
    }

    @PostMapping("/trainers/save")
    public String saveTrainer(@Valid @ModelAttribute("trainerForm") TrainerFormRequest request,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("trainers", trainerService.getAllTrainers());
            return "admin/trainers";
        }
        try {
            trainerService.saveTrainer(request);
            redirectAttributes.addFlashAttribute("successMessage",
                    request.getId() != null ? "Trainer updated." : "Trainer created successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/trainers";
    }

    @PostMapping("/trainers/delete/{id}")
    public String deleteTrainer(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        trainerService.deleteTrainer(id);
        redirectAttributes.addFlashAttribute("successMessage", "Trainer removed.");
        return "redirect:/admin/trainers";
    }

    // --- Membership Plans & Records ---

    @GetMapping("/plans")
    public String plans(@RequestParam(value = "editId", required = false) Long editId, Model model) {
        MembershipPlanRequest form = new MembershipPlanRequest();
        if (editId != null) {
            MembershipPlan existing = membershipService.getPlanById(editId);
            form.setId(existing.getId());
            form.setName(existing.getName());
            form.setDescription(existing.getDescription());
            form.setDurationMonths(existing.getDurationMonths());
            form.setPrice(existing.getPrice());
            form.setFeatures(existing.getFeatures());
            form.setPopular(existing.isPopular());
            form.setActive(existing.isActive());
        }
        model.addAttribute("planForm", form);
        model.addAttribute("plans", membershipService.getAllPlans());
        return "admin/plans";
    }

    @PostMapping("/plans/save")
    public String savePlan(@Valid @ModelAttribute("planForm") MembershipPlanRequest request,
                           BindingResult result,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("plans", membershipService.getAllPlans());
            return "admin/plans";
        }
        membershipService.savePlan(request);
        redirectAttributes.addFlashAttribute("successMessage", "Membership plan saved.");
        return "redirect:/admin/plans";
    }

    @GetMapping("/memberships")
    public String memberships(Model model) {
        model.addAttribute("memberships", membershipService.getAllMemberships());
        return "admin/memberships";
    }

    // --- Trainer Assignments ---

    @GetMapping("/assignments")
    public String assignments(Model model) {
        model.addAttribute("members", userService.findAllMembers());
        model.addAttribute("trainers", trainerService.getActiveTrainers());
        model.addAttribute("assignments", trainerService.getAllAssignments());
        return "admin/assignments";
    }

    @PostMapping("/assignments/assign")
    public String assignTrainer(@RequestParam("memberId") Long memberId,
                                @RequestParam("trainerId") Long trainerId,
                                @RequestParam(value = "notes", required = false) String notes,
                                RedirectAttributes redirectAttributes) {
        trainerService.assignTrainerToMember(memberId, trainerId, notes);
        redirectAttributes.addFlashAttribute("successMessage", "Trainer assigned to member successfully.");
        return "redirect:/admin/assignments";
    }

    // --- All Workouts ---

    @GetMapping("/workouts")
    public String workouts(Model model) {
        model.addAttribute("workouts", workoutService.getAllRecentWorkouts());
        return "admin/workouts";
    }
}
