package com.fitzone;

import com.fitzone.dto.*;
import com.fitzone.model.*;
import com.fitzone.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FitZoneApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private MembershipService membershipService;

    @Autowired
    private WorkoutService workoutService;

    @Autowired
    private TrainerService trainerService;

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void oopsInheritanceAndPolymorphismWorkCorrectly() {
        User member = new Member("Test Member", "m1@fitzone.test", "9999999999", "hash");
        User trainer = new Trainer("Test Trainer", "t1@fitzone.test", "8888888888", "hash",
                "Strength", 4, null, "Bio");
        User admin = new Admin("Test Admin", "a1@fitzone.test", "7777777777", "hash", "SUPER");

        assertThat(member.getDashboardType()).isEqualTo("MEMBER_DASHBOARD");
        assertThat(trainer.getDashboardType()).isEqualTo("TRAINER_DASHBOARD");
        assertThat(admin.getDashboardType()).isEqualTo("ADMIN_DASHBOARD");

        assertThat(member.getDefaultRedirectUrl()).isEqualTo("/member/dashboard");
        assertThat(trainer.getDefaultRedirectUrl()).isEqualTo("/trainer/dashboard");
        assertThat(admin.getDefaultRedirectUrl()).isEqualTo("/admin/dashboard");
    }

    @Test
    void memberRegistrationHashesPasswordAndPreventsDuplicateEmail() {
        RegistrationRequest req = new RegistrationRequest();
        req.setFullName("Ananya Rao");
        req.setEmail("ananya@fitzone.test");
        req.setPhone("9876543210");
        req.setPassword("Secret@123");
        req.setConfirmPassword("Secret@123");

        Member saved = userService.registerMember(req);
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getPasswordHash()).isNotEqualTo("Secret@123");
        assertThat(passwordEncoder.matches("Secret@123", saved.getPasswordHash())).isTrue();

        assertThatThrownBy(() -> userService.registerMember(req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void membershipSelectionCalculatesExpiryDateAccurately() {
        RegistrationRequest req = new RegistrationRequest();
        req.setFullName("Vikram Singh");
        req.setEmail("vikram@fitzone.test");
        req.setPhone("9123456789");
        req.setPassword("Pass@123");
        req.setConfirmPassword("Pass@123");
        Member member = userService.registerMember(req);

        List<MembershipPlan> plans = membershipService.getActivePlans();
        MembershipPlan standard = plans.stream()
                .filter(p -> "STANDARD".equals(p.getName()))
                .findFirst()
                .orElseThrow();

        Membership membership = membershipService.subscribeMemberToPlan(member, standard.getId(), "Simulated test");
        assertThat(membership.getStatus()).isEqualTo("ACTIVE");
        assertThat(membership.getStartDate()).isEqualTo(LocalDate.now());
        assertThat(membership.getEndDate()).isEqualTo(LocalDate.now().plusMonths(3));
    }

    @Test
    void workoutCrudAndOwnershipCheckWork() {
        Member owner = userService.findMemberById(
                userService.findByEmail("member@fitzone.local").getId()
        );

        RegistrationRequest otherReq = new RegistrationRequest();
        otherReq.setFullName("Other User");
        otherReq.setEmail("other@fitzone.test");
        otherReq.setPhone("9000000001");
        otherReq.setPassword("Pass@123");
        otherReq.setConfirmPassword("Pass@123");
        Member otherMember = userService.registerMember(otherReq);

        WorkoutRequest wReq = new WorkoutRequest();
        wReq.setExerciseName("Barbell Back Squat");
        wReq.setWeightKg(new BigDecimal("100.0"));
        wReq.setSets(5);
        wReq.setReps(5);
        wReq.setWorkoutDate(LocalDate.now());

        Workout created = workoutService.saveWorkout(owner, wReq);
        assertThat(created.getTotalVolume()).isEqualByComparingTo("2500.0");

        // Another member cannot access or delete owner's workout
        assertThatThrownBy(() -> workoutService.deleteOwnedWorkout(created.getId(), otherMember.getId()))
                .isInstanceOf(SecurityException.class);

        // Owner can edit and delete
        wReq.setId(created.getId());
        wReq.setWeightKg(new BigDecimal("110.0"));
        Workout updated = workoutService.saveWorkout(owner, wReq);
        assertThat(updated.getWeightKg()).isEqualByComparingTo("110.0");

        workoutService.deleteOwnedWorkout(created.getId(), owner.getId());
    }

    @Test
    void trainerCreationAssignmentAndAdminStatsWork() {
        TrainerFormRequest tReq = new TrainerFormRequest();
        tReq.setFullName("Coach Kiran");
        tReq.setEmail("kiran.coach@fitzone.test");
        tReq.setPhone("9988776655");
        tReq.setPassword("Coach@123");
        tReq.setSpecialization("Olympic Lifting");
        tReq.setExperienceYears(6);

        Trainer trainer = trainerService.saveTrainer(tReq);
        Member member = (Member) userService.findByEmail("member@fitzone.local");

        TrainerAssignment assignment = trainerService.assignTrainerToMember(member.getId(), trainer.getId(), "Test assign");
        assertThat(assignment.getStatus()).isEqualTo("ACTIVE");

        WorkoutPlanRequest wpReq = new WorkoutPlanRequest();
        wpReq.setMemberId(member.getId());
        wpReq.setTitle("Strength Peaking");
        wpReq.setGoal("Increase Squat 1RM");
        wpReq.setDifficultyLevel("ADVANCED");
        wpReq.setScheduleDetails("Mon: Squat\nWed: Bench\nFri: Deadlift");

        WorkoutPlan plan = trainerService.saveWorkoutPlan(trainer, wpReq);
        assertThat(plan.getId()).isNotNull();

        Map<String, Object> adminStats = dashboardService.getAdminDashboardStats();
        assertThat((Long) adminStats.get("totalMembers")).isGreaterThanOrEqualTo(1L);
        assertThat((Long) adminStats.get("totalTrainers")).isGreaterThanOrEqualTo(1L);
    }

    @Test
    void publicHomepageAndAuthPagesLoad() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/login")).andExpect(status().isOk());
        mockMvc.perform(get("/register")).andExpect(status().isOk());
    }

    @Test
    @WithUserDetails("member@fitzone.local")
    void memberCanAccessMemberDashboardButNotAdminOrTrainer() throws Exception {
        mockMvc.perform(get("/member/dashboard")).andExpect(status().isOk());
        mockMvc.perform(get("/member/workouts")).andExpect(status().isOk());
        mockMvc.perform(get("/member/membership")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/dashboard")).andExpect(status().isForbidden());
        mockMvc.perform(get("/trainer/dashboard")).andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("trainer@fitzone.local")
    void trainerCanAccessTrainerDashboardAndPlans() throws Exception {
        mockMvc.perform(get("/trainer/dashboard")).andExpect(status().isOk());
        mockMvc.perform(get("/trainer/plans")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/dashboard")).andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("admin@fitzone.local")
    void adminCanAccessAllAdminPages() throws Exception {
        mockMvc.perform(get("/admin/dashboard")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/members")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/trainers")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/plans")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/memberships")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/assignments")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/workouts")).andExpect(status().isOk());
    }

    @Test
    void registrationEndpointValidatesAndCreatesMember() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Web Test Member")
                        .param("email", "webtest@fitzone.test")
                        .param("phone", "9876501234")
                        .param("password", "Pass@123")
                        .param("confirmPassword", "Pass@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }
}
