package org.sportsclub.dam.sports_club_manager.domain.budget;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Positive;

@Embeddable
public record Season(
        @Positive @Column(name = "season_start_year", nullable = false) int startYear,
        @Positive @Column(name = "season_end_year", nullable = false) int endYear) {
    public Season {
        if (startYear <= 0 || endYear != startYear + 1) {
            throw new IllegalArgumentException("A season must contain two consecutive positive years.");
        }
    }

    @Override
    public String toString() { return startYear + "-" + endYear; }
}
