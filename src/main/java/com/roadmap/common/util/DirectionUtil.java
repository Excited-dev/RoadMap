package com.roadmap.common.util;

public class DirectionUtil {
    private static final String[] DIRECTIONS = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};

    public static String getCardinalDirection(float yaw) {
        float normalized = ((yaw % 360) + 360) % 360;
        int index = (int) ((normalized + 22.5f) / 45.0f) % 8;
        return DIRECTIONS[index];
    }
}
