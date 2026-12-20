package com.placeiq.entity.enums;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Tracks a student's application progression and centralizes allowed state transitions
 * so workflow rules live with the domain state itself instead of scattered conditionals.
 */
public enum ApplicationStatus {
    APPLIED,
    SHORTLISTED,
    INTERVIEWING,
    SELECTED,
    REJECTED;

    private static final Map<ApplicationStatus, Set<ApplicationStatus>> ALLOWED_TRANSITIONS =
            new EnumMap<>(ApplicationStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(APPLIED, EnumSet.of(SHORTLISTED, REJECTED));
        ALLOWED_TRANSITIONS.put(SHORTLISTED, EnumSet.of(INTERVIEWING, REJECTED));
        ALLOWED_TRANSITIONS.put(INTERVIEWING, EnumSet.of(SELECTED, REJECTED));
        ALLOWED_TRANSITIONS.put(SELECTED, EnumSet.noneOf(ApplicationStatus.class));
        ALLOWED_TRANSITIONS.put(REJECTED, EnumSet.noneOf(ApplicationStatus.class));
    }

    public boolean canTransitionTo(ApplicationStatus target) {
        return target != null && ALLOWED_TRANSITIONS.getOrDefault(this, Set.of()).contains(target);
    }

    public Set<ApplicationStatus> allowedNextStatuses() {
        return Set.copyOf(ALLOWED_TRANSITIONS.getOrDefault(this, Set.of()));
    }
}
