# Healing Touch – mobile massage website

A bilingual (Bulgarian / English) website for **Healing Touch**, a real mobile massage and physiotherapy
business in Ruse, Bulgaria. Clients see the massages, prices and reviews, check whether the therapist
travels to their village, and get in touch by phone, WhatsApp, Viber or Messenger. There is no online
booking on purpose: every visit is arranged personally.

Built as a portfolio project with **Spring Boot 4**, **Thymeleaf** and **Spring Data JPA**.

<!-- Screenshots: save them in docs/screenshots/ and they appear here -->
| Home | Prices | Phone |
|---|---|---|
| ![Home page](docs/screenshots/home.png) | ![Price list](docs/screenshots/prices.png) | ![Home page on a phone](docs/screenshots/phone.png) |

## Features

- **6 pages:** home, massages, physiotherapy, prices, about, contact
- **Bulgarian and English** – one click to switch, the choice is remembered in a cookie (Spring `MessageSource`, `LocaleChangeInterceptor`)
- **Prices, massages and reviews in two YAML files** (`content/massages.yml`, `content/reviews.yml`), loaded into an H2 database at start – one source of truth for the home page, the massages page and the price list
- **Rating calculated from the reviews** (average and count), never typed by hand
- **Village checker** – type a town or village and see instantly whether it is in the service area (Cyrillic or Latin)
- **Responsive design** for desktop, tablet and phone, with a ☰ menu built without JavaScript (`<details>`)
- **SEO:** a unique title and description per page and language, `hreflang` + canonical links, Open Graph tags,
  JSON-LD structured data (`HealthAndBeautyBusiness`), generated `sitemap.xml` and `robots.txt`
- **Spring Security:** public pages are open, `/admin/**` requires a login, CSRF protection is on
- **Accessibility:** large text and buttons for clients aged 15–95, keyboard focus styles, `alt` texts, `aria-live` results

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.2 (Spring MVC, Spring Data JPA, Spring Security, Validation) |
| Views | Thymeleaf fragments, plain CSS (custom properties, grid, flexbox), a little vanilla JavaScript |
| Database | H2 (in memory), Hibernate 7 – content in YAML files |
| Tools | Maven, Lombok, Spring Boot DevTools, IntelliJ IDEA |

## How it is built

```
Browser → Spring Security filter chain → Controller → Service → Repository → H2 (filled from YAML)
                                              ↓
                                   Model → Thymeleaf template → HTML
```

```
src/main/java/io/github/xekue/htmassage
├── config/       Security, languages, data seeders (fill an empty database on first start)
├── model/        JPA entities: Massage, MassageOption, Review
├── repository/   Spring Data repositories
├── service/      Business logic + view records (MassageCardView, PriceGroup, RatingSummary ...)
└── web/          Controllers: pages, SEO (sitemap, robots.txt)

src/main/resources
├── templates/    Thymeleaf pages + fragments (head, header, footer, price list, call-to-action)
├── static/       site.css, village-checker.js, images
└── messages*.properties   all texts in Bulgarian (default) and English
```

Each massage has its texts in both languages; the service picks the visitor's language and hands the
template a ready-made record, so templates never deal with database entities or `if bg / else en`.

## Run it locally

**You need:** Java 21. No database to install – H2 runs inside the app.

```bash
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

Open <http://localhost:8080> (Bulgarian) or <http://localhost:8080/?lang=en> (English).

To change prices or add a review, edit `src/main/resources/content/massages.yml` or `reviews.yml` and restart.

## Roadmap

- [x] Pages, design, Bulgarian / English
- [x] Massages, prices and reviews from YAML files (H2)
- [x] SEO
- [ ] Static export of every page (BG + EN)
- [ ] GitHub Actions: build, export and deploy by FTP on every commit
- [ ] "Open now / closed" badge from the working hours
- [ ] Tests (service and controller)
- [ ] Deployment with a real domain and HTTPS

## Author

**Nural Yordanov** – junior Java developer and physiotherapist from Ruse, Bulgaria.
GitHub: [@Xekue](https://github.com/Xekue)
