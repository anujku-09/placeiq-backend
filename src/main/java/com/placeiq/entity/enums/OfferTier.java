package com.placeiq.entity.enums;

/**
 * Compensation tier for a placement drive or offer.
 * Numeric rank drives the campus "one-job-per-tier upgrade" policy:
 * a placed student can only apply to drives with a strictly higher rank.
 */
public enum OfferTier {
    REGULAR(1),
    DREAM(2),
    SUPER_DREAM(3);

    private final int rank;

    OfferTier(int rank) {
        this.rank = rank;
    }

    public int getRank() {
        return rank;
    }

    public boolean isStrictlyHigherThan(OfferTier other) {
        return other == null || this.rank > other.rank;
    }
}
