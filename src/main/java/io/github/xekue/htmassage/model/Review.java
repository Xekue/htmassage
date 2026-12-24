package io.github.xekue.htmassage.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Step 6c: a client review, copied by hand from Google (decided on 18 Dec 2026:
 * Google's terms do not allow storing reviews taken from their API).
 *
 * The text stays in the language the client wrote it in.
 * visible = false hides it from the page, but it still counts in the average rating,
 * so hiding a bad review never makes the rating look better than it is.
 */
@Entity
@Table(name = "reviews")
@Getter
@Setter
@NoArgsConstructor
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String authorName;

    /** 1 to 5 */
    @Column(nullable = false)
    private int stars;

    /** Empty for star-only ratings (they count in the average, but are not shown) */
    @Column(length = 1000)
    private String text;

    @Column(nullable = false)
    private boolean visible = true;

    /** Order on the page: 1 = first */
    @Column(nullable = false)
    private int sortOrder;

    public Review(String authorName, int stars, String text, int sortOrder) {
        this.authorName = authorName;
        this.stars = stars;
        this.text = text;
        this.sortOrder = sortOrder;
    }
}
