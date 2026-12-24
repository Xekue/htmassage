package io.github.xekue.htmassage.service;

/**
 * Step 6c: one line of the price list, e.g. "Класически масаж · 60 мин · €40".
 * slug is used for the link to the massage on the Massages page.
 */
public record PriceRow(String name, String detail, String price, String slug) {
}
