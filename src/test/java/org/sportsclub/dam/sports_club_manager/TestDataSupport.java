package org.sportsclub.dam.sports_club_manager;

import org.sportsclub.dam.sports_club_manager.domain.budget.Season;

import java.util.UUID;

public final class TestDataSupport {
    private TestDataSupport() { }

    public static int uniqueJersey() {
        return 100_000_000 + (int) (Math.abs(UUID.randomUUID().getMostSignificantBits()) % 1_800_000_000L);
    }

    public static Season uniqueSeason() {
        int start = 3000 + (int) (Math.abs(UUID.randomUUID().getMostSignificantBits()) % 900_000_000L);
        return new Season(start, start + 1);
    }

    public static String uniqueUsername(String prefix) {
        return prefix + "-" + UUID.randomUUID();
    }

    public static String uniqueName(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
