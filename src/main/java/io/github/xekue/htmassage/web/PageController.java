package io.github.xekue.htmassage.web;

import io.github.xekue.htmassage.service.MassageService;
import io.github.xekue.htmassage.service.ServiceAreaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Locale;

/**
 * Step 6c: the other public pages of the site.
 * Step 9: every page answers on two addresses: /prices (Bulgarian) and /en/prices (English).
 * The Locale parameter is already the right language (WebConfig.PathLocaleResolver).
 *
 * Pages with fixed text (Kinesitherapy, About) need no data - their texts are in messages_*.properties.
 */
@Controller
public class PageController {

    private final MassageService massageService;
    private final ServiceAreaService serviceAreaService;

    public PageController(MassageService massageService, ServiceAreaService serviceAreaService) {
        this.massageService = massageService;
        this.serviceAreaService = serviceAreaService;
    }

    @GetMapping({"/massages", "/en/massages"})
    public String massages(Model model, Locale locale) {
        model.addAttribute("massages", massageService.getMassageDetails(locale));
        return "massages";
    }

    @GetMapping({"/kinesitherapy", "/en/kinesitherapy"})
    public String kinesitherapy() {
        return "kinesitherapy";
    }

    @GetMapping({"/prices", "/en/prices"})
    public String prices(Model model, Locale locale) {
        model.addAttribute("priceGroups", massageService.getPriceGroups(locale));
        return "prices";
    }

    @GetMapping({"/about", "/en/about"})
    public String about() {
        return "about";
    }

    @GetMapping({"/contact", "/en/contact"})
    public String contact(Model model) {
        model.addAttribute("places", serviceAreaService.getPlaces());
        return "contact";
    }

    /** Shown by the web host for addresses that do not exist (exported as 404.html) */
    @GetMapping("/not-found")
    public String notFound() {
        return "not-found";
    }
}
