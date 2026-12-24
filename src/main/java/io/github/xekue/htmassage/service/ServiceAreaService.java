package io.github.xekue.htmassage.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

/**
 * Step 6c: the places I travel to (about 30 min from Ruse), for the Contacts page.
 * Kept in code for now - they rarely change. Each place has a Bulgarian and a Latin name,
 * so the village checker finds "Сливо поле" whether you type in Cyrillic or Latin.
 */
@Service
public class ServiceAreaService {

    /** One place with both spellings */
    public record Place(String nameBg, String nameEn) {
        /** The name to show for this language */
        public String name(Locale locale) {
            return "en".equals(locale.getLanguage()) ? nameEn : nameBg;
        }
    }

    private static final List<Place> PLACES = List.of(
            new Place("Русе", "Ruse"),
            new Place("Басарбово", "Basarbovo"),
            new Place("Бръшлен", "Brashlen"),
            new Place("Бъзън", "Bazan"),
            new Place("Ветово", "Vetovo"),
            new Place("Глоджево", "Glodzhevo"),
            new Place("Долно Абланово", "Dolno Ablanovo"),
            new Place("Иваново", "Ivanovo"),
            new Place("Мартен", "Marten"),
            new Place("Николово", "Nikolovo"),
            new Place("Ново село", "Novo Selo"),
            new Place("Пиргово", "Pirgovo"),
            new Place("Просена", "Prosena"),
            new Place("Сандрово", "Sandrovo"),
            new Place("Семерджиево", "Semerdzhievo"),
            new Place("Сливо поле", "Slivo Pole"),
            new Place("Тетово", "Tetovo"),
            new Place("Хотанца", "Hotantsa"),
            new Place("Червена вода", "Chervena Voda"),
            new Place("Щръклево", "Shtraklevo"),
            new Place("Ястребово", "Yastrebovo")
    );

    public List<Place> getPlaces() {
        return PLACES;
    }
}
