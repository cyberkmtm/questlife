package com.example.questlife;

import android.graphics.Color;

public class GameEngine {

    public static final int XP_PER_LEVEL = 1000;

    public static int calculateXP(int difficulty) {
        switch (difficulty) {
            case 1: return 100;
            case 2: return 250;
            case 3: return 500;
            default: return 50;
        }
    }

    // Logic to check if user opened app yesterday vs today
    public static boolean isConsecutiveDay(long lastLoginTime) {
        // Calendar logic to compare days ...
        return true;
    }
    public static int getLevel(int totalXp) {
        return (totalXp / XP_PER_LEVEL) + 1;
    }

    public static int getProgressInLevel(int totalXp) {
        return (totalXp % XP_PER_LEVEL) / 10;
    }

    public static int getDifficultyColor(int difficulty) {
        switch (difficulty) {
            case 1: return Color.parseColor("#00E676"); // Neon Green
            case 2: return Color.parseColor("#00E5FF"); // Neon Cyan
            case 3: return Color.parseColor("#FF1744"); // Neon Red
            default: return Color.GRAY;
        }

    }
    // NEW: Returns background color based on User Level
    public static int getLevelColor(int level) {
        if (level == 1) return Color.parseColor("#6200EE"); // Novice (Purple)
        if (level < 5) return Color.parseColor("#1976D2");  // Apprentice (Blue)
        if (level < 10) return Color.parseColor("#FF8F00"); // Expert (Gold)
        if (level < 20) return Color.parseColor("#C62828"); // Master (Red)
        return Color.parseColor("#212121");                 // Legend (Black)
    }
}