package com.fitzone.oop;

/**
 * Demonstrates static object tracking without storing the serial number inside
 * the object instance itself, enforcing a maximum of 10 active passes (BCSOO307 Part A-6).
 */
public class GymPassTracker {

    private static final int MAX_PASSES = 10;
    private static final GymPassTracker[] createdPasses = new GymPassTracker[MAX_PASSES];
    private static int count = 0;

    private final String passLabel;

    private GymPassTracker(String passLabel) {
        this.passLabel = passLabel;
    }

    public static synchronized GymPassTracker getInstance(String passLabel) {
        if (count >= MAX_PASSES) {
            return null;
        }
        GymPassTracker instance = new GymPassTracker(passLabel);
        createdPasses[count] = instance;
        count++;
        return instance;
    }

    public static int printCreationOrder(GymPassTracker obj) {
        if (obj == null) {
            return -1;
        }
        for (int i = 0; i < count; i++) {
            if (createdPasses[i] == obj) {
                return i + 1;
            }
        }
        return -1;
    }

    public static String printContentByOrder(int objSno) {
        if (objSno < 1 || objSno > count) {
            return null;
        }
        return createdPasses[objSno - 1].getPassLabel();
    }

    public static synchronized void resetForTest() {
        for (int i = 0; i < MAX_PASSES; i++) {
            createdPasses[i] = null;
        }
        count = 0;
    }

    public String getPassLabel() {
        return passLabel;
    }
}
