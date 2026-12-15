package com.fitzone.controller;

import com.fitzone.dto.MemberProfileRequest;
import com.fitzone.dto.WorkoutRequest;
import com.fitzone.model.Member;
import com.fitzone.model.Workout;
import com.fitzone.security.FitZoneUserDetails;
import com.fitzone.service.DashboardService;
import com.fitzone.service.MembershipService;
import com.fitzone.service.TrainerService;
import com.fitzone.service.UserService;
import com.fitzone.service.WorkoutService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/member")
public class MemberController {

    private final UserService userService;
    private final DashboardService dashboardService;
    private final MembershipService membershipService;
    private final WorkoutService workoutService;
    private final TrainerService trainerService;

    public MemberController(UserService userService,
                            DashboardService dashboardService,
                            MembershipService membershipService,
                            WorkoutService workoutService,
                            TrainerService trainerService) {
        this.userService = userService;
        this.dashboardService = dashboardService;
        this.membershipService = membershipService;
        this.workoutService = workoutService;
        this.trainerService = trainerService;
    }

    private Member currentMember(FitZoneUserDetails principal) {
        return userService.findMemberById(principal.getUser().getId());
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal FitZoneUserDetails principal, Model model) {
        Member member = currentMember(principal);
        model.addAttribute("member", member);
        model.addAttribute("dashboardType", member.getDashboardType());
        model.addAllAttributes(dashboardService.getMemberDashboardStats(member.getId()));
        return "member/dashboard";
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal FitZoneUserDetails principal, Model model) {
        Member member = currentMember(principal);
        MemberProfileRequest form = new MemberProfileRequest();
        form.setFullName(member.getFullName());
        form.setPhone(member.getPhone());
        form.setEmergencyContact(member.getEmergencyContact());
        model.addAttribute("member", member);
        model.addAttribute("profileRequest", form);
        return "member/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal FitZoneUserDetails principal,
                                @Valid @ModelAttribute("profileRequest") MemberProfileRequest request,
                                BindingResult result,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        Member member = currentMember(principal);
        if (result.hasErrors()) {
            model.addAttribute("member", member);
            return "member/profile";
        }
        userService.updateMemberProfile(member.getId(), request);
        redirectAttributes.addFlashAttribute("successMessage", "Your profile has been updated.");
        return "redirect:/member/profile";
    }

    @GetMapping("/membership")
    public String membership(@AuthenticationPrincipal FitZoneUserDetails principal, Model model) {
        Member member = currentMember(principal);
        model.addAttribute("member", member);
        model.addAttribute("plans", membershipService.getActivePlans());
        model.addAttribute("activeMembership", membershipService.getActiveMembershipForMember(member.getId()).orElse(null));
        model.addAttribute("history", membershipService.getMembershipHistoryForMember(member.getId()));
        return "member/membership";
    }

    @PostMapping("/membership/select")
    public String selectMembership(@AuthenticationPrincipal FitZoneUserDetails principal,
                                   @RequestParam("planId") Long planId,
                                   @RequestParam(value = "paymentNote", required = false) String paymentNote,
                                   RedirectAttributes redirectAttributes) {
        Member member = currentMember(principal);
        try {
            membershipService.subscribeMemberToPlan(member, planId, paymentNote);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Membership activated! (Simulated college payment confirmation recorded.)");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/member/membership";
    }

    @GetMapping("/workouts")
    public String workouts(@AuthenticationPrincipal FitZoneUserDetails principal,
                           @RequestParam(value = "editId", required = false) Long editId,
                           Model model) {
        Member member = currentMember(principal);
        WorkoutRequest form = new WorkoutRequest();
        if (editId != null) {
            Workout existing = workoutService.getOwnedWorkout(editId, member.getId());
            form.setId(existing.getId());
            form.setExerciseId(existing.getExercise() != null ? existing.getExercise().getId() : null);
            form.setExerciseName(existing.getExerciseName());
            form.setWeightKg(existing.getWeightKg());
            form.setSets(existing.getSets());
            form.setReps(existing.getReps());
            form.setWorkoutDate(existing.getWorkoutDate());
            form.setNotes(existing.getNotes());
        }
        model.addAttribute("member", member);
        model.addAttribute("workoutRequest", form);
        model.addAttribute("workouts", workoutService.getMemberWorkouts(member.getId()));
        model.addAttribute("exercises", workoutService.getAllExercises());
        model.addAttribute("totalVolume", workoutService.getTotalVolumeForMember(member.getId()));
        model.addAttribute("chartData", workoutService.getWorkoutChartData(member.getId()));
        return "member/workouts";
    }

    @PostMapping("/workouts/save")
    public String saveWorkout(@AuthenticationPrincipal FitZoneUserDetails principal,
                              @Valid @ModelAttribute("workoutRequest") WorkoutRequest request,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        Member member = currentMember(principal);
        if (result.hasErrors()) {
            model.addAttribute("member", member);
            model.addAttribute("workouts", workoutService.getMemberWorkouts(member.getId()));
            model.addAttribute("exercises", workoutService.getAllExercises());
            model.addAttribute("totalVolume", workoutService.getTotalVolumeForMember(member.getId()));
            model.addAttribute("chartData", workoutService.getWorkoutChartData(member.getId()));
            return "member/workouts";
        }
        workoutService.saveWorkout(member, request);
        redirectAttributes.addFlashAttribute("successMessage",
                request.getId() != null ? "Workout record updated." : "Workout logged successfully!");
        return "redirect:/member/workouts";
    }

    @PostMapping("/workouts/delete/{id}")
    public String deleteWorkout(@AuthenticationPrincipal FitZoneUserDetails principal,
                                @PathVariable("id") Long id,
                                RedirectAttributes redirectAttributes) {
        Member member = currentMember(principal);
        workoutService.deleteOwnedWorkout(id, member.getId());
        redirectAttributes.addFlashAttribute("successMessage", "Workout record deleted.");
        return "redirect:/member/workouts";
    }

    @GetMapping("/trainers")
    public String trainers(@AuthenticationPrincipal FitZoneUserDetails principal, Model model) {
        Member member = currentMember(principal);
        model.addAttribute("member", member);
        model.addAttribute("assignedTrainer", trainerService.getActiveAssignmentForMember(member.getId()).orElse(null));
        model.addAttribute("trainers", trainerService.getActiveTrainers());
        model.addAttribute("workoutPlans", trainerService.getWorkoutPlansForMember(member.getId()));
        return "member/trainers";
    }
}
