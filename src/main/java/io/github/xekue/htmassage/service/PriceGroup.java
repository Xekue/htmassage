package io.github.xekue.htmassage.service;

import java.util.List;

/**
 * Step 6c: a titled block of the price list ("Масажи", "Антицелулитни процедури").
 * titleKey is a key from messages_*.properties, so the template translates it.
 */
public record PriceGroup(String titleKey, List<PriceRow> rows) {
}
