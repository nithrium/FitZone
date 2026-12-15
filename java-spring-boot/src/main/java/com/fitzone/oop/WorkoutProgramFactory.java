package com.fitzone.oop;

/**
 * Demonstrates the Factory Method Design Pattern (BCSOO307 Part A-8)
 * for FITZONE training program creation.
 */
public class WorkoutProgramFactory {

    public interface WorkoutProgram {
        String getSpecifications();
    }

    public static class StrengthProgram implements WorkoutProgram {
        @Override
        public String getSpecifications() {
            return "Strength Program: 5x5 compound lifts, heavy progressive overload.";
        }
    }

    public static class HypertrophyProgram implements WorkoutProgram {
        @Override
        public String getSpecifications() {
            return "Hypertrophy Program: 4x10-12 controlled volume, muscle isolation.";
        }
    }

    public static class CardioProgram implements WorkoutProgram {
        @Override
        public String getSpecifications() {
            return "Cardio Program: HIIT intervals, sled pushes, and endurance conditioning.";
        }
    }

    public static WorkoutProgram getProgram(String programType) {
        if (programType == null) {
            return null;
        }
        if (programType.equalsIgnoreCase("strength")) {
            return new StrengthProgram();
        } else if (programType.equalsIgnoreCase("hypertrophy")) {
            return new HypertrophyProgram();
        } else if (programType.equalsIgnoreCase("cardio")) {
            return new CardioProgram();
        }
        return null;
    }
}
