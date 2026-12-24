package io.github.xekue.htmassage.service;

/**
 * Step 6b: what ONE massage card on the page needs, already in the visitor's language.
 *
 * A record is an immutable data class: Java writes the constructor, getters,
 * equals, hashCode and toString. In Thymeleaf you read it as ${m.name}.
 *
 * Why not send the entity to the template?
 *  - the template would need if/else for every BG/EN text
 *  - the page would depend on the database structure
 *  - lazy-loaded fields could fail after the transaction is closed
 */
public record MassageCardView(
        String slug,
        String name,
        String tagline,
        String summary,
        String goodFor,
        String optionsNote,
        String imageFile,
        String mainOptionLabel, // "60 мин" or "Крака"
        String priceText        // "€40" or "от €35"
) {
}
