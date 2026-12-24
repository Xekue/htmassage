package io.github.xekue.htmassage.service;

/**
 * Step 6c: "★ 4.9 · 15 отзива" - calculated from the database, never typed by hand.
 */
public record RatingSummary(double average, long count) {

    /** 4.87 -> "4.9" (always one decimal, with a dot) */
    public String formattedAverage() {
        return String.format(java.util.Locale.ROOT, "%.1f", average);
    }
}
