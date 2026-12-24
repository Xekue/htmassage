package io.github.xekue.htmassage.service;

import java.util.List;

/**
 * Step 6c: one massage on the Massages page, already in the visitor's language.
 * benefits is a list, so the template can show it as bullet points.
 */
public record MassageDetailView(
        String slug,
        String name,
        String tagline,
        String description,
        List<String> benefits,
        String whoFor,
        String note,          // may be null - the template only shows it when present
        String optionsNote,
        String imageFile,
        String priceLine      // "60 мин · €40" or "от €35"
) {
}
