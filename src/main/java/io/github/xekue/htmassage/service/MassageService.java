package io.github.xekue.htmassage.service;

import io.github.xekue.htmassage.model.Massage;
import io.github.xekue.htmassage.model.MassageCategory;
import io.github.xekue.htmassage.model.MassageOption;
import io.github.xekue.htmassage.repository.MassageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Step 6b: business logic for massages.
 * Step 6c: + the Massages page and the price list.
 *
 * Controller -> Service -> Repository -> database.
 * The controllers only ask "give me X for this language";
 * HOW it is built lives here, so the home page, the Massages page and the
 * Prices page all show the same names and prices from ONE place.
 */
@Service
public class MassageService {

    private final MassageRepository massageRepository;

    // Constructor injection: Spring passes the repository in. No @Autowired needed with one constructor.
    public MassageService(MassageRepository massageRepository) {
        this.massageRepository = massageRepository;
    }

    /** Cards for the home page */
    @Transactional(readOnly = true) // read-only: no changes, a bit faster
    public List<MassageCardView> getMassageCards(Locale locale) {
        boolean en = isEnglish(locale);
        return massageRepository.findAllByActiveTrueOrderBySortOrderAsc()
                .stream()
                .map(massage -> toCard(massage, en))
                .toList();
    }

    /** Full descriptions for the Massages page */
    @Transactional(readOnly = true)
    public List<MassageDetailView> getMassageDetails(Locale locale) {
        boolean en = isEnglish(locale);
        return massageRepository.findAllByActiveTrueOrderBySortOrderAsc()
                .stream()
                .map(massage -> toDetail(massage, en))
                .toList();
    }

    /**
     * Price list, grouped: first the massages, then the anti-cellulite treatments.
     * Every option is its own line, so when you add a 90 min price in the admin panel
     * it appears here automatically.
     */
    @Transactional(readOnly = true)
    public List<PriceGroup> getPriceGroups(Locale locale) {
        boolean en = isEnglish(locale);
        List<PriceRow> massageRows = new ArrayList<>();
        List<PriceRow> antiCelluliteRows = new ArrayList<>();

        for (Massage massage : massageRepository.findAllByActiveTrueOrderBySortOrderAsc()) {
            String name = en ? massage.getNameEn() : massage.getNameBg();
            boolean antiCellulite = massage.getCategory() == MassageCategory.ANTI_CELLULITE;

            for (MassageOption option : massage.getOptions()) {
                PriceRow row;
                if (option.getDurationMinutes() != null) {
                    // "Класически масаж" · "60 мин" · "€40"
                    row = new PriceRow(name, minutes(option.getDurationMinutes(), en), euro(option.getPriceEur()), massage.getSlug());
                } else {
                    // "Антицелулитен масаж – крака" · "" · "€35"
                    String label = en ? option.getLabelEn() : option.getLabelBg();
                    row = new PriceRow(name + " – " + label.toLowerCase(locale), "", euro(option.getPriceEur()), massage.getSlug());
                }
                (antiCellulite ? antiCelluliteRows : massageRows).add(row);
            }
        }

        List<PriceGroup> groups = new ArrayList<>();
        groups.add(new PriceGroup("prices.group.massages", massageRows));
        if (!antiCelluliteRows.isEmpty()) {
            groups.add(new PriceGroup("prices.group.antiCellulite", antiCelluliteRows));
        }
        return groups;
    }

    // ---------------------------------------------------------------- helpers

    private MassageCardView toCard(Massage m, boolean en) {
        List<MassageOption> options = m.getOptions();
        MassageOption main = options.isEmpty() ? null : options.get(0); // the shortest / cheapest one

        return new MassageCardView(
                m.getSlug(),
                en ? m.getNameEn() : m.getNameBg(),
                en ? m.getTaglineEn() : m.getTaglineBg(),
                en ? m.getSummaryEn() : m.getSummaryBg(),
                en ? m.getGoodForEn() : m.getGoodForBg(),
                en ? m.getOptionsNoteEn() : m.getOptionsNoteBg(),
                m.getImageFile(),
                main == null ? "" : optionLabel(main, en),
                priceText(options, en)
        );
    }

    private MassageDetailView toDetail(Massage m, boolean en) {
        List<MassageOption> options = m.getOptions();
        String priceText = priceText(options, en);
        // "60 мин · €40" - or only "от €35" when the first option is an area, not a duration
        String priceLine = (!options.isEmpty() && options.get(0).getDurationMinutes() != null && options.size() == 1)
                ? minutes(options.get(0).getDurationMinutes(), en) + " · " + priceText
                : priceText;

        return new MassageDetailView(
                m.getSlug(),
                en ? m.getNameEn() : m.getNameBg(),
                en ? m.getTaglineEn() : m.getTaglineBg(),
                en ? m.getDescriptionEn() : m.getDescriptionBg(),
                splitLines(en ? m.getBenefitsEn() : m.getBenefitsBg()),
                en ? m.getWhoForEn() : m.getWhoForBg(),
                en ? m.getNoteEn() : m.getNoteBg(),
                en ? m.getOptionsNoteEn() : m.getOptionsNoteBg(),
                m.getImageFile(),
                priceLine
        );
    }

    /** "€40" for one price, "от €35" / "from €35" when the options have different prices */
    private String priceText(List<MassageOption> options, boolean en) {
        if (options.isEmpty()) {
            return "";
        }
        int minPrice = options.stream()
                .map(MassageOption::getPriceEur)
                .min(Comparator.naturalOrder())
                .orElse(0);
        boolean severalPrices = options.stream().map(MassageOption::getPriceEur).distinct().count() > 1;
        return (severalPrices ? (en ? "from " : "от ") : "") + euro(minPrice);
    }

    /** "60 мин" / "60 min", or the area label when the option has no duration */
    private String optionLabel(MassageOption option, boolean en) {
        if (option.getDurationMinutes() != null) {
            return minutes(option.getDurationMinutes(), en);
        }
        return en ? option.getLabelEn() : option.getLabelBg();
    }

    private static String minutes(int minutes, boolean en) {
        return minutes + (en ? " min" : " мин");
    }

    private static String euro(int amount) {
        return "€" + amount;
    }

    /** "a\nb\nc" -> ["a", "b", "c"]; empty list when there is no text */
    private static List<String> splitLines(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return Arrays.stream(text.split("\\R")) // \R = any line break (\n, \r\n ...)
                .map(String::strip)
                .filter(line -> !line.isEmpty())
                .toList();
    }

    private static boolean isEnglish(Locale locale) {
        return "en".equals(locale.getLanguage());
    }
}
