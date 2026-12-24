package io.github.xekue.htmassage.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Step 6b: one bookable option of a massage with its price, e.g. "60 мин – €40".
 *
 * Most options are defined by duration. Some are defined by area instead
 * (anti-cellulite: "Крака" / "Крака + гръб"), so durationMinutes can be null
 * and the label is used.
 *
 * Prices are whole euros (Integer). In the admin step you change them from /admin/prices.
 */
@Entity
@Table(name = "massage_options")
@Getter
@Setter
@NoArgsConstructor
public class MassageOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Many options -> one massage. LAZY = load the massage only when it is really needed. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "massage_id")
    private Massage massage;

    @Column(nullable = false)
    private int sortOrder;

    /** 30, 50, 60, 90, 120 ... or null when the option is an area, not a duration */
    private Integer durationMinutes;

    /** Only for options without a duration, e.g. "Крака" / "Legs" */
    @Column(length = 60)
    private String labelBg;
    @Column(length = 60)
    private String labelEn;

    @Column(nullable = false)
    private Integer priceEur;

    /** Short helper constructors used by the data seeder */
    public static MassageOption ofDuration(int minutes, int priceEur) {
        MassageOption option = new MassageOption();
        option.setDurationMinutes(minutes);
        option.setPriceEur(priceEur);
        return option;
    }

    public static MassageOption ofLabel(String labelBg, String labelEn, int priceEur) {
        MassageOption option = new MassageOption();
        option.setLabelBg(labelBg);
        option.setLabelEn(labelEn);
        option.setPriceEur(priceEur);
        return option;
    }
}
