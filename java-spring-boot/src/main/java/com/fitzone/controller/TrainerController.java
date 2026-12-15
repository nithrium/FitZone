package com.fitzone.controller;

import com.fitzone.dto.WorkoutPlanRequest;
import com.fitzone.model.Trainer;
import com.fitzone.model.WorkoutPlan;
import com.fitzone.security.FitZoneUserDetails;
import com.fitzone.service.DashboardService;
import com.fitzone.service.TrainerService;
import com.fitzone.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/trainer")
public class TrainerController {

    private final TrainerService trainerService;
    private final DashboardService dashboardService;
    private final UserService userService;

    public TrainerController(TrainerService trainerService,
                             DashboardService dashboardService,
                             UserService userService) {
        this.trainerService = trainerService;
        this.dashboardService = dashboardService;
        this.userService = userService;
    }

    private Trainer currentTrainer(FitZoneUserDetails principal) {
        return trainerService.getTrainerById(principal.getUser().getId());
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal FitZoneUserDetails principal, Model model) {
        Trainer trainer = currentTrainer(principal);
        model.addAttribute("trainer", trainer);
        model.addAttribute("dashboardType", trainer.getDashboardType());
        model.addAllAttributes(dashboardService.getTrainerDashboardStats(trainer.getId()));
        return "trainer/dashboard";
    }

    @GetMapping("/members/{memberId}/workouts")
    public String viewMemberWorkouts(@AuthenticationPrincipal FitZoneUserDetails principal,
                                     @PathVariable("memberId") Long memberId,
                                     Model model) {
        Trainer trainer = currentTrainer(principal);
        model.addAttribute("trainer", trainer);
        model.addAttribute("member", userService.findMemberById(memberId));
        model.addAttribute("workouts", trainerService.getAuthorizedMemberWorkouts(trainer.getId(), memberId));
        return "trainer/member-workouts";
    }

    @GetMapping("/plans")
    public String workoutPlans(@AuthenticationPrincipal FitZoneUserDetails principal,
                               @RequestParam(value = "editId", required = false) Long editId,
                               Model model) {
        Trainer trainer = currentTrainer(principal);
        WorkoutPlanRequest form = new WorkoutPlanRequest();
        if (editId != null) {
            WorkoutPlan existing = trainerService.getOwnedWorkoutPlan(editId, trainer.getId());
            form.setId(existing.getId());
            form.setMemberId(existing.getMember().getId());
            form.setTitle(existing.getTitle());
            form.setGoal(existing.getGoal());
            form.setDifficultyLevel(existing.getDifficultyLevel());
            form.setScheduleDetails(existing.getScheduleDetails());
            form.setStatus(existing.getStatus());
        }
        model.addAttribute("trainer", trainer);
        model.addAttribute("workoutPlanRequest", form);
        model.addAttribute("assignments", trainerService.getAssignedMembersForTrainer(trainer.getId()));
        model.addAttribute("workoutPlans", trainerService.getWorkoutPlansByTrainer(trainer.getId()));
        return "trainer/plans";
    }

    @PostMapping("/plans/save")
    public String saveWorkoutPlan(@AuthenticationPrincipal FitZoneUserDetails principal,
                                  @Valid @ModelAttribute("workoutPlanRequest") WorkoutPlanRequest request,
                                  BindingResult result,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        Trainer trainer = currentTrainer(principal);
        if (result.hasErrors()) {
            model.addAttribute("trainer", trainer);
            model.addAttribute("assignments", trainerService.getAssignedMembersForTrainer(trainer.getId()));
            model.addAttribute("workoutPlans", trainerService.getWorkoutPlansByTrainer(trainer.getId()));
            return "trainer/plans";
        }
        trainerService.saveWorkoutPlan(trainer, request);
        redirectAttributes.addFlashAttribute("successMessage",
                request.getId() != null ? "Workout plan updated." : "Workout plan created for member.");
        return "redirect:/trainer/plans";
    }
}
