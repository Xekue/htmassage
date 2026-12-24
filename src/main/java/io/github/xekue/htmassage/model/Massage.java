package io.github.xekue.htmassage.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Step 6b: one type of massage (Класически, Релаксиращ ...).
 * Step 6c: + the longer texts for the Massages page and a category for the price list.
 *
 * Every text exists twice: ...Bg and ...En. The service picks the right one
 * for the visitor's language, so templates never have to think about it.
 *
 * Prices are NOT here: one massage can have several options (60 / 90 / 120 min),
 * each with its own price -> see MassageOption.
 *
 * Lombok: @Getter/@Setter write the getters and setters for us at compile time.
 * We do not use @Data on entities, because its equals/hashCode/toString can
 * load the whole options list by accident.
 */
@Entity
@Table(name = "massages")
@Getter
@Setter
@NoArgsConstructor // JPA needs an empty constructor
public class Massage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // MySQL AUTO_INCREMENT
    private Long id;

    /** Short English id used in links, e.g. /massages#classic */
    @Column(nullable = false, unique = true, length = 40)
    private String slug;

    /** Order on the page: 1 = first */
    @Column(nullable = false)
    private int sortOrder;

    /** File name in static/images, e.g. massage-classic.webp */
    @Column(nullable = false, length = 80)
    private String imageFile;

    /**
     * MASSAGE or ANTI_CELLULITE - decides the group on the price list.
     * Nullable on purpose: Hibernate adds this column to an existing table (ddl-auto=update),
     * and old rows have no value yet. null is treated as MASSAGE.
     */
    @Enumerated(EnumType.STRING) // stored as text "MASSAGE", not as a number - safe if the enum order changes
    @Column(length = 20)
    private MassageCategory category;

    /** Hidden massages stay in the database but are not shown on the site */
    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false, length = 80)
    private String nameBg;
    @Column(nullable = false, length = 80)
    private String nameEn;

    @Column(length = 120)
    private String taglineBg;
    @Column(length = 120)
    private String taglineEn;

    @Column(length = 500)
    private String summaryBg;
    @Column(length = 500)
    private String summaryEn;

    @Column(length = 250)
    private String goodForBg;
    @Column(length = 250)
    private String goodForEn;

    // --- Longer texts for the Massages page (Step 6c) ---

    /** "Какво представлява" */
    @Column(length = 600)
    private String descriptionBg;
    @Column(length = 600)
    private String descriptionEn;

    /** "За какво помага" - one benefit per line (split by new line in the service) */
    @Column(length = 600)
    private String benefitsBg;
    @Column(length = 600)
    private String benefitsEn;

    /** "Подходящ за" */
    @Column(length = 300)
    private String whoForBg;
    @Column(length = 300)
    private String whoForEn;

    /** Optional warning, e.g. "При скорошна травма първо се обадете" */
    @Column(length = 300)
    private String noteBg;
    @Column(length = 300)
    private String noteEn;

    /** e.g. "Предлага се в 60 / 90 / 120 мин." */
    @Column(length = 120)
    private String optionsNoteBg;
    @Column(length = 120)
    private String optionsNoteEn;

    /**
     * One massage -> many options.
     * mappedBy = the field in MassageOption that owns the relation.
     * cascade ALL + orphanRemoval: saving/deleting a massage also saves/deletes its options.
     */
    @OneToMany(mappedBy = "massage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<MassageOption> options = new ArrayList<>();

    /** Keeps both sides of the relation in sync - always add options through this method. */
    public void addOption(MassageOption option) {
        option.setMassage(this);
        option.setSortOrder(options.size() + 1);
        options.add(option);
    }
}
