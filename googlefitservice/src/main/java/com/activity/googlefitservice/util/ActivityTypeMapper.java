package com.activity.googlefitservice.util;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ActivityTypeMapper {
    private static final Map<String, String> MAP = new HashMap<>();
    static {
        MAP.put("running", "RUNNING");
        MAP.put("walk", "WALKING");
        MAP.put("walking", "WALKING");
        MAP.put("on_foot", "WALKING");
        MAP.put("biking", "CYCLING");
        MAP.put("cycling", "CYCLING");
        MAP.put("swimming", "SWIMMING");
        MAP.put("strength_training", "WEIGHT_TRAINING");
        MAP.put("yoga", "YOGA");
        MAP.put("aerobics", "CARDIO");
        MAP.put("stretching", "STRETCHING");
    }

    public static String toActivityType(String googleActivityName) {
        if (googleActivityName == null) return "OTHER";
        String key = googleActivityName.toLowerCase(Locale.ROOT).replace(' ', '_');
        return MAP.getOrDefault(key, "OTHER");
    }
}
