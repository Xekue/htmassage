package io.github.xekue.htmassage.repository;

import io.github.xekue.htmassage.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Step 6c: database access for reviews.
 */
public interface ReviewRepository extends JpaRepository<Review, Long> {

    /** The reviews shown on the page, in your chosen order */
    List<Review> findAllByVisibleTrueOrderBySortOrderAsc();

    /**
     * JPQL (queries on entities, not tables). AVG over ALL reviews - hidden ones too.
     * Returns null when there are no reviews yet.
     */
    @Query("SELECT AVG(r.stars) FROM Review r")
    Double findAverageStars();
}
