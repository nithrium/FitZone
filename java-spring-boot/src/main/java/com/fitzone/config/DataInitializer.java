package com.fitzone.config;

import com.fitzone.model.*;
import com.fitzone.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final MembershipPlanRepository planRepository;
    private final ExerciseRepository exerciseRepository;
    private final UserRepository userRepository;
    private final TrainerRepository trainerRepository;
    private final MemberRepository memberRepository;
    private final MembershipRepository membershipRepository;
    private final TrainerAssignmentRepository assignmentRepository;
    private final WorkoutRepository workoutRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${fitzone.seed.demo-data:false}")
    private boolean seedDemoData;

    public DataInitializer(MembershipPlanRepository planRepository,
                           ExerciseRepository exerciseRepository,
                           UserRepository userRepository,
                           TrainerRepository trainerRepository,
                           MemberRepository memberRepository,
                           MembershipRepository membershipRepository,
                           TrainerAssignmentRepository assignmentRepository,
                           WorkoutRepository workoutRepository,
                           PasswordEncoder passwordEncoder) {
        this.planRepository = planRepository;
        this.exerciseRepository = exerciseRepository;
        this.userRepository = userRepository;
        this.trainerRepository = trainerRepository;
        this.memberRepository = memberRepository;
        this.membershipRepository = membershipRepository;
        this.assignmentRepository = assignmentRepository;
        this.workoutRepository = workoutRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedPlansIfMissing();
        seedExercisesIfMissing();
        if (seedDemoData) {
            seedDemoAccountsIfMissing();
        }
    }

    private void seedPlansIfMissing() {
        if (planRepository.count() == 0) {
            planRepository.saveAll(List.of(
                    new MembershipPlan("BASIC",
                            "Essential gym floor access for beginners building a consistent routine.",
                            1, new BigDecimal("999.00"),
                            "Full Gym Floor Access|Cardio & Strength Zone|Locker Room & Showers|Mobile Workout Tracker",
                            false, true),
                    new MembershipPlan("STANDARD",
                            "Our most popular 3-month transformation pass with trainer guidance.",
                            3, new BigDecimal("2499.00"),
                            "Full 24/7 Gym Access|1 Trainer Assessment/Month|Custom Workout Plan|Progress Analytics Dashboard|Locker & Sauna Access",
                            true, true),
                    new MembershipPlan("PREMIUM",
                            "Complete 12-month elite performance membership with dedicated coaching.",
                            12, new BigDecimal("7999.00"),
                            "Unlimited 24/7 Elite Access|Dedicated Personal Trainer|Weekly Progress Reviews|Nutrition & Recovery Guidance|Priority Group Classes|Guest Passes Included",
                            false, true)
            ));
        }
    }

    private void seedExercisesIfMissing() {
        if (exerciseRepository.count() == 0) {
            exerciseRepository.saveAll(List.of(
                    new Exercise("Barbell Bench Press", "Strength", "Chest", "Barbell & Bench", "Compound horizontal push movement."),
                    new Exercise("Barbell Back Squat", "Strength", "Legs", "Squat Rack", "Primary lower-body compound lift."),
                    new Exercise("Conventional Deadlift", "Strength", "Back", "Barbell", "Full posterior chain pull."),
                    new Exercise("Overhead Shoulder Press", "Strength", "Shoulders", "Barbell", "Vertical push for deltoid strength."),
                    new Exercise("Lat Pulldown", "Hypertrophy", "Back", "Cable Machine", "Vertical pull for latissimus dorsi."),
                    new Exercise("Dumbbell Bicep Curl", "Hypertrophy", "Arms", "Dumbbells", "Isolation movement for biceps."),
                    new Exercise("Plank Hold", "Core", "Abdominals", "Bodyweight", "Isometric core stability hold."),
                    new Exercise("Treadmill HIIT Sprint", "Cardio", "Full Body", "Treadmill", "High-intensity interval conditioning.")
            ));
        }
    }

    private void seedDemoAccountsIfMissing() {
        if (userRepository.findByEmailIgnoreCase("admin@fitzone.local").isEmpty()) {
            Admin admin = new Admin(
                    "FitZone Director",
                    "admin@fitzone.local",
                    "+91 98765 00001",
                    passwordEncoder.encode("Admin@123"),
                    "SUPER_ADMIN"
            );
            userRepository.save(admin);
        }

        Trainer trainer1 = userRepository.findByEmailIgnoreCase("trainer@fitzone.local")
                .filter(Trainer.class::isInstance)
                .map(Trainer.class::cast)
                .orElseGet(() -> trainerRepository.save(new Trainer(
                        "Arjun Rathore",
                        "trainer@fitzone.local",
                        "+91 98765 00002",
                        passwordEncoder.encode("Trainer@123"),
                        "Strength & Hypertrophy",
                        7,
                        "https://images.unsplash.com/photo-1567013127542-490d757e51fc?auto=format&fit=crop&w=700&q=80",
                        "CSCS certified strength specialist focused on progressive overload and athletic conditioning."
                )));

        if (userRepository.findByEmailIgnoreCase("maya@fitzone.local").isEmpty()) {
            trainerRepository.save(new Trainer(
                    "Maya Deshmukh",
                    "maya@fitzone.local",
                    "+91 98765 00003",
                    passwordEncoder.encode("Trainer@123"),
                    "HIIT, Mobility & Fat Loss",
                    5,
                    "https://images.unsplash.com/photo-1518611012118-696072aa579a?auto=format&fit=crop&w=700&q=80",
                    "Functional conditioning coach helping members build endurance, mobility, and sustainable habits."
            ));
        }

        if (userRepository.findByEmailIgnoreCase("member@fitzone.local").isEmpty()) {
            Member member = new Member(
                    "Rohan Sharma",
                    "member@fitzone.local",
                    "+91 98765 00004",
                    passwordEncoder.encode("Member@123")
            );
            member.setMembershipNumber("FZ-DEMO0001");
            member.setEmergencyContact("+91 98765 00099");
            member = memberRepository.save(member);

            MembershipPlan standard = planRepository.findByNameIgnoreCase("STANDARD").orElse(null);
            if (standard != null) {
                Membership m = new Membership();
                m.setMember(member);
                m.setPlan(standard);
                m.setStartDate(LocalDate.now().minusDays(10));
                m.setEndDate(LocalDate.now().plusMonths(3).minusDays(10));
                m.setStatus("ACTIVE");
                m.setAmountPaid(standard.getPrice());
                m.setPaymentReference("SIM-PAY-DEMO001");
                m.setPaymentNote("Demo seeded membership");
                membershipRepository.save(m);
            }

            TrainerAssignment assignment = new TrainerAssignment();
            assignment.setMember(member);
            assignment.setTrainer(trainer1);
            assignment.setAssignedDate(LocalDate.now().minusDays(7));
            assignment.setStatus("ACTIVE");
            assignment.setNotes("Initial onboarding assignment");
            assignmentRepository.save(assignment);

            Workout w = new Workout();
            w.setMember(member);
            w.setExerciseName("Barbell Bench Press");
            w.setWeightKg(new BigDecimal("65.0"));
            w.setSets(4);
            w.setReps(8);
            w.setWorkoutDate(LocalDate.now().minusDays(1));
            w.setNotes("Smooth controlled tempo");
            workoutRepository.save(w);
        }
    }
}
