package io.github.xekue.htmassage.service;

import io.github.xekue.htmassage.model.Review;
import io.github.xekue.htmassage.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Step 6c: reviews and the floating rating.
 * The admin panel (later step) adds new reviews; the rating updates by itself.
 */
@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    /** Visible reviews that have a text (star-only ratings are not shown as cards) */
    @Transactional(readOnly = true)
    public List<Review> getVisibleReviews() {
        return reviewRepository.findAllByVisibleTrueOrderBySortOrderAsc()
                .stream()
                .filter(review -> review.getText() != null && !review.getText().isBlank())
                .toList();
    }

    /** Average of ALL reviews (hidden ones included) + how many there are */
    @Transactional(readOnly = true)
    public RatingSummary getRatingSummary() {
        long count = reviewRepository.count();
        Double average = reviewRepository.findAverageStars();
        return new RatingSummary(average == null ? 0 : average, count);
    }
}
