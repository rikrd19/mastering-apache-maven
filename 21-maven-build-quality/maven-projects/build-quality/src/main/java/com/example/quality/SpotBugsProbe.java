package com.example.quality;

import java.util.Objects;

/**
 * Demonstration class used in Lab 21 to trigger and fix the SpotBugs
 * {@code HE_EQUALS_USE_HASHCODE} defect by implementing both {@link #equals(Object)}
 * and {@link #hashCode()} consistently.
 */
public class SpotBugsProbe {

    private final String name;

    public SpotBugsProbe(String name) {
        this.name = name;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof SpotBugsProbe)) {
            return false;
        }

        SpotBugsProbe other = (SpotBugsProbe) obj;
        return Objects.equals(name, other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}
