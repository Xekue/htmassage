package io.github.xekue.htmassage.config;

import io.github.xekue.htmassage.model.Massage;
import io.github.xekue.htmassage.model.MassageCategory;
import io.github.xekue.htmassage.model.MassageOption;
import io.github.xekue.htmassage.model.Review;
import io.github.xekue.htmassage.repository.MassageRepository;
import io.github.xekue.htmassage.repository.ReviewRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * Step 8: loads the site content from two files into the database at every start.
 *
 *   src/main/resources/content/massages.yml  -> massages + prices
 *   src/main/resources/content/reviews.yml   -> reviews
 *
 * Why files instead of MySQL: the live site is built by GitHub Actions and hosted as
 * plain HTML, so there is no database server online. The files are the "admin panel":
 * you edit them on GitHub, and every change is saved in the history.
 *
 * The database is H2 in memory (see application.properties): it is created empty at start,
 * filled from the files here, and the rest of the app (repositories, services, pages)
 * works exactly as before.
 *
 * If a file has a mistake (missing price, 6 stars ...), the app stops with a clear message.
 * On GitHub this makes the build fail, so a broken page never goes online.
 */
@Component
public class ContentLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ContentLoader.class);

    private static final String MASSAGES_FILE = "content/massages.yml";
    private static final String REVIEWS_FILE = "content/reviews.yml";

    private final MassageRepository massageRepository;
    private final ReviewRepository reviewRepository;

    public ContentLoader(MassageRepository massageRepository, ReviewRepository reviewRepository) {
        this.massageRepository = massageRepository;
        this.reviewRepository = reviewRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        List<Map<String, Object>> massages = readList(MASSAGES_FILE);
        for (int i = 0; i < massages.size(); i++) {
            massageRepository.save(toMassage(massages.get(i), i + 1));
        }

        List<Map<String, Object>> reviews = readList(REVIEWS_FILE);
        for (int i = 0; i < reviews.size(); i++) {
            reviewRepository.save(toReview(reviews.get(i), i + 1));
        }

        log.info("Content loaded: {} massages, {} reviews", massages.size(), reviews.size());
    }

    // ------------------------------------------------------------------ massages

    private Massage toMassage(Map<String, Object> data, int order) {
        String where = MASSAGES_FILE + ", massage #" + order;

        Massage m = new Massage();
        m.setSortOrder(order);
        m.setSlug(requiredText(data, "slug", where));
        m.setImageFile(requiredText(data, "image", where));
        m.setActive(!Boolean.FALSE.equals(data.get("active")));   // missing = true
        m.setCategory(category(data.get("category"), where));

        m.setNameBg(requiredText(section(data, "name", where), "bg", where + " name"));
        m.setNameEn(requiredText(section(data, "name", where), "en", where + " name"));
        m.setTaglineBg(text(data, "tagline", "bg"));
        m.setTaglineEn(text(data, "tagline", "en"));
        m.setSummaryBg(text(data, "summary", "bg"));
        m.setSummaryEn(text(data, "summary", "en"));
        m.setGoodForBg(text(data, "goodFor", "bg"));
        m.setGoodForEn(text(data, "goodFor", "en"));
        m.setDescriptionBg(text(data, "description", "bg"));
        m.setDescriptionEn(text(data, "description", "en"));
        m.setWhoForBg(text(data, "whoFor", "bg"));
        m.setWhoForEn(text(data, "whoFor", "en"));
        m.setNoteBg(text(data, "note", "bg"));
        m.setNoteEn(text(data, "note", "en"));
        m.setOptionsNoteBg(text(data, "optionsNote", "bg"));
        m.setOptionsNoteEn(text(data, "optionsNote", "en"));

        // the entity keeps benefits as one text, one benefit per line
        m.setBenefitsBg(lines(data, "benefits", "bg"));
        m.setBenefitsEn(lines(data, "benefits", "en"));

        Object options = data.get("options");
        if (!(options instanceof List<?> list) || list.isEmpty()) {
            throw new IllegalStateException(where + ": needs at least one price under 'options'");
        }
        for (Object item : list) {
            m.addOption(toOption(asMap(item, where + " options"), where));
        }
        return m;
    }

    private MassageOption toOption(Map<String, Object> data, String where) {
        int price = requiredInt(data, "price", where + " option");
        if (price <= 0) {
            throw new IllegalStateException(where + ": price must be more than 0");
        }
        if (data.get("minutes") != null) {
            return MassageOption.ofDuration(requiredInt(data, "minutes", where + " option"), price);
        }
        Map<String, Object> label = section(data, "label", where + " option (needs 'minutes' or 'label')");
        return MassageOption.ofLabel(requiredText(label, "bg", where), requiredText(label, "en", where), price);
    }

    private MassageCategory category(Object value, String where) {
        if (value == null) {
            return MassageCategory.MASSAGE;
        }
        try {
            return MassageCategory.valueOf(value.toString().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(where + ": category must be MASSAGE or ANTI_CELLULITE, not '" + value + "'");
        }
    }

    // ------------------------------------------------------------------ reviews

    private Review toReview(Map<String, Object> data, int order) {
        String where = REVIEWS_FILE + ", review #" + order;
        int stars = requiredInt(data, "stars", where);
        if (stars < 1 || stars > 5) {
            throw new IllegalStateException(where + ": stars must be from 1 to 5, not " + stars);
        }
        Object text = data.get("text");
        Review review = new Review(requiredText(data, "author", where), stars,
                text == null ? "" : text.toString().strip(), order);
        review.setVisible(!Boolean.FALSE.equals(data.get("visible")));
        return review;
    }

    // ------------------------------------------------------------------ reading YAML

    /** Reads a YAML file that is a list ("- ..." items) of maps */
    private List<Map<String, Object>> readList(String path) {
        // SafeConstructor: only plain lists, maps, texts and numbers - never Java objects from the file
        Yaml yaml = new Yaml(new SafeConstructor(new LoaderOptions()));
        try (InputStream in = new ClassPathResource(path).getInputStream()) {
            Object data = yaml.load(in);
            if (!(data instanceof List<?> list)) {
                throw new IllegalStateException(path + ": must be a list of items starting with '- '");
            }
            return list.stream().map(item -> asMap(item, path)).toList();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + path, e);
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> asMap(Object value, String where) {
        if (value instanceof Map<?, ?> map) {
            return (Map<String, Object>) map;
        }
        throw new IllegalStateException(where + ": expected 'key: value' lines, got '" + value + "'");
    }

    /** The {bg, en} block under a key, e.g. name: { bg: ..., en: ... } */
    private static Map<String, Object> section(Map<String, Object> data, String key, String where) {
        Object value = data.get(key);
        if (value == null) {
            throw new IllegalStateException(where + ": '" + key + "' is missing");
        }
        return asMap(value, where + " " + key);
    }

    /** Optional text: data.key.lang, or null when missing */
    private static String text(Map<String, Object> data, String key, String lang) {
        if (!(data.get(key) instanceof Map<?, ?> block)) {
            return null;
        }
        Object value = block.get(lang);
        return value == null || value.toString().isBlank() ? null : value.toString().strip();
    }

    /** A list of texts joined with new lines, or null */
    private static String lines(Map<String, Object> data, String key, String lang) {
        if (!(data.get(key) instanceof Map<?, ?> block) || !(block.get(lang) instanceof List<?> items)) {
            return null;
        }
        return String.join("\n", items.stream().map(Object::toString).map(String::strip).toList());
    }

    private static String requiredText(Map<String, Object> data, String key, String where) {
        Object value = data.get(key);
        if (value == null || value.toString().isBlank()) {
            throw new IllegalStateException(where + ": '" + key + "' is missing");
        }
        return value.toString().strip();
    }

    private static int requiredInt(Map<String, Object> data, String key, String where) {
        Object value = data.get(key);
        if (value instanceof Number number) {
            return number.intValue();
        }
        throw new IllegalStateException(where + ": '" + key + "' must be a whole number, not '" + value + "'");
    }
}
