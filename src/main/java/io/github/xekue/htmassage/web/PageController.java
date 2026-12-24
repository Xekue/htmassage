package io.github.xekue.htmassage.web;

import io.github.xekue.htmassage.service.MassageService;
import io.github.xekue.htmassage.service.ServiceAreaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Locale;

/**
 * Step 6c: the other public pages of the site.
 * Each method = one URL = one template in src/main/resources/templates.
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

    @GetMapping("/massages")
    public String massages(Model model, Locale locale) {
        model.addAttribute("massages", massageService.getMassageDetails(locale));
        return "massages";
    }

    @GetMapping("/kinesitherapy")
    public String kinesitherapy() {
        return "kinesitherapy";
    }

    @GetMapping("/prices")
    public String prices(Model model, Locale locale) {
        model.addAttribute("priceGroups", massageService.getPriceGroups(locale));
        return "prices";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/contact")
    public String contact(Model model) {
        model.addAttribute("places", serviceAreaService.getPlaces());
        return "contact";
    }
}
