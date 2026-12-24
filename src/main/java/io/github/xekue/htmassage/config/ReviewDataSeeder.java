package io.github.xekue.htmassage.config;

import io.github.xekue.htmassage.model.Review;
import io.github.xekue.htmassage.repository.ReviewRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Step 6c: puts your 6 Google reviews into an EMPTY reviews table.
 * After that, new reviews are added from the admin panel and this class does nothing.
 *
 * Tip: Google shows 15 ratings. Add the other ones (also star-only ratings, with an
 * empty text) from the admin panel, and the rating on the site will match Google's.
 */
@Component
public class ReviewDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ReviewDataSeeder.class);

    private final ReviewRepository reviewRepository;

    public ReviewDataSeeder(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (reviewRepository.count() > 0) {
            return;
        }

        List<Review> reviews = List.of(
                new Review("Виктория Д.", 5,
                        "За първи път ми се случи да не ходя на масаж, а масажът да дойде при мен. Страхотен кинезитерапевт, изслуша всичките ми проблеми и подходи с внимание към нуждите ми, препоръчвам с две ръце", 1),
                new Review("Боряна Г.", 5,
                        "Професионалист на ниво. С индивидуален подход според проблема и съответно страхотен резултат. Силно препоръчвам", 2),
                new Review("Tom B.", 5,
                        "Great massage and very convenient that Nural comes at home with good gear. Great guy as well. Definitely recommend him", 3),
                new Review("Павел К.", 5,
                        "Добър масажист, с опит и образование в сферата. Удобно предлага масаж в дома на клиента, масажното легло е комфортно. Многообразие от видове масажи. Препоръчвам", 4),
                new Review("Елис М.", 5,
                        "Много удобна услуга за Русе, Кинезитерапевта беше много внимателен и учтив. Препоръчвам!", 5),
                new Review("Havva K.", 5,
                        "In Bulgaria the best massage ever!! My husband and I, love this massage. He is good trained and professional we love it. We recommend Just enjoy the professional massage.", 6)
        );

        reviewRepository.saveAll(reviews);
        log.info("Seeded {} reviews", reviews.size());
    }
}
