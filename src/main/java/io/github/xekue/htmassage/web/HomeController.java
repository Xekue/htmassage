package io.github.xekue.htmassage.web;

import io.github.xekue.htmassage.service.MassageService;
import io.github.xekue.htmassage.service.ReviewService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Locale;

/**
 * Step 3: the first page of the site.
 * Step 5: the tagline moved to messages_*.properties, so it is translated automatically.
 * Step 6b: the massage cards come from the database through MassageService.
 * Step 6c: + the price list and the reviews with the floating rating.
 * Step 9: also answers on /en/ for the English home page.
 *
 * Request flow for GET /:
 *   Browser -> Security filter chain (/ is public) -> DispatcherServlet
 *   -> this controller -> services -> repositories -> MySQL
 *   -> Model -> templates/home.html (Thymeleaf) -> HTML back to the browser
 */
@Controller // returns the NAME of a template (an HTML page), not JSON like @RestController
public class HomeController {

    private final MassageService massageService;
    private final ReviewService reviewService;

    public HomeController(MassageService massageService, ReviewService reviewService) {
        this.massageService = massageService;
        this.reviewService = reviewService;
    }

    /**
     * Locale is filled in by Spring from the LocaleResolver:
     * "bg" for /, "en" for /en/ (Step 9).
     */
    @GetMapping({"/", "/en", "/en/"})
    public String home(Model model, Locale locale) {
        model.addAttribute("massages", massageService.getMassageCards(locale));
        model.addAttribute("priceGroups", massageService.getPriceGroups(locale));
        model.addAttribute("reviews", reviewService.getVisibleReviews());
        model.addAttribute("rating", reviewService.getRatingSummary());

        // "home" -> Thymeleaf looks for src/main/resources/templates/home.html
        return "home";
    }
}
