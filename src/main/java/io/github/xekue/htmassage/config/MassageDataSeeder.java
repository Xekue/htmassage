package io.github.xekue.htmassage.config;

import io.github.xekue.htmassage.model.Massage;
import io.github.xekue.htmassage.model.MassageCategory;
import io.github.xekue.htmassage.model.MassageOption;
import io.github.xekue.htmassage.repository.MassageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Step 6b: fills an EMPTY database with the 8 massages and their prices.
 * Step 6c: also fills the longer texts for the Massages page.
 *
 * CommandLineRunner.run() is called once, right after the app has started.
 * For every massage below:
 *  - not in the database yet           -> it is created with its prices
 *  - already there but without details -> only the missing Massages-page texts are added
 *  - already there with details        -> nothing happens, your changes are kept
 *
 * Prices are never overwritten here - later you change them from the admin panel.
 * Only the base price of each massage is known for now; the 90 / 120 min prices
 * are added from the admin panel when you decide them.
 */
@Component
public class MassageDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(MassageDataSeeder.class);

    private final MassageRepository massageRepository;

    public MassageDataSeeder(MassageRepository massageRepository) {
        this.massageRepository = massageRepository;
    }

    /** All texts of one massage, so the list below stays readable. "\n" separates the benefits. */
    private record SeedMassage(int order, String slug, String image, MassageCategory category,
                               String nameBg, String nameEn,
                               String taglineBg, String taglineEn,
                               String summaryBg, String summaryEn,
                               String goodForBg, String goodForEn,
                               String optionsNoteBg, String optionsNoteEn,
                               String descriptionBg, String descriptionEn,
                               String benefitsBg, String benefitsEn,
                               String whoForBg, String whoForEn,
                               String noteBg, String noteEn,
                               List<MassageOption> options) {
    }

    @Override
    @Transactional
    public void run(String... args) {
        int created = 0;
        int updated = 0;

        for (SeedMassage seed : seedData()) {
            Massage existing = massageRepository.findBySlug(seed.slug()).orElse(null);

            if (existing == null) {
                Massage massage = new Massage();
                fillCardTexts(massage, seed);
                fillDetails(massage, seed);
                seed.options().forEach(massage::addOption);
                massageRepository.save(massage);
                created++;
            } else if (existing.getDescriptionBg() == null) {
                fillDetails(existing, seed); // saved automatically at the end of the transaction
                updated++;
            }
        }

        if (created + updated > 0) {
            log.info("Massage data: {} created, {} updated with page texts", created, updated);
        }
    }

    private static void fillCardTexts(Massage m, SeedMassage s) {
        m.setSortOrder(s.order());
        m.setSlug(s.slug());
        m.setImageFile(s.image());
        m.setNameBg(s.nameBg());
        m.setNameEn(s.nameEn());
        m.setTaglineBg(s.taglineBg());
        m.setTaglineEn(s.taglineEn());
        m.setSummaryBg(s.summaryBg());
        m.setSummaryEn(s.summaryEn());
        m.setGoodForBg(s.goodForBg());
        m.setGoodForEn(s.goodForEn());
        m.setOptionsNoteBg(s.optionsNoteBg());
        m.setOptionsNoteEn(s.optionsNoteEn());
    }

    private static void fillDetails(Massage m, SeedMassage s) {
        m.setCategory(s.category());
        m.setDescriptionBg(s.descriptionBg());
        m.setDescriptionEn(s.descriptionEn());
        m.setBenefitsBg(s.benefitsBg());
        m.setBenefitsEn(s.benefitsEn());
        m.setWhoForBg(s.whoForBg());
        m.setWhoForEn(s.whoForEn());
        m.setNoteBg(s.noteBg());
        m.setNoteEn(s.noteEn());
    }

    private static List<SeedMassage> seedData() {
        return List.of(
                new SeedMassage(1, "classic", "massage-classic.webp", MassageCategory.MASSAGE,
                        "Класически масаж", "Classic massage",
                        "Класиката, която винаги помага.", "The classic that always helps.",
                        "Масаж на цялото тяло с класически техники – поглаждане, разтриване и месене. Отпуска мускулите и подобрява кръвообращението.",
                        "A full-body massage with classic techniques – stroking, rubbing and kneading. Relaxes the muscles and improves circulation.",
                        "умора, напрежение, редовна грижа за тялото.", "tiredness, tension, regular care for your body.",
                        "Предлага се в 60 / 90 / 120 мин.", "Available in 60 / 90 / 120 min.",
                        "Масаж на цялото тяло с класически техники – поглаждане, разтриване, месене и вибрации. Натискът е умерен, а темпото се съобразява с вас.",
                        "A full-body massage with classic techniques – stroking, rubbing, kneading and vibration. Moderate pressure, at a pace that suits you.",
                        "Отпуска напрегнатите мускули\nПодобрява кръвообращението\nНамалява умората и стреса",
                        "Relaxes tense muscles\nImproves circulation\nReduces fatigue and stress",
                        "Всеки, който иска редовна грижа за тялото – включително за първи масаж.",
                        "Anyone who wants regular care for their body – including first-timers.",
                        null,
                        null,
                        List.of(MassageOption.ofDuration(60, 40))),

                new SeedMassage(2, "relaxing", "massage-relaxing.webp", MassageCategory.MASSAGE,
                        "Релаксиращ масаж", "Relaxing massage",
                        "Спокойствие за тялото и ума.", "Calm for body and mind.",
                        "Бавни, плавни движения и ароматни масла. Намалява стреса и помага за по-добър сън.",
                        "Slow, flowing strokes and aromatic oils. Reduces stress and helps you sleep better.",
                        "стрес, безсъние, първи масаж.", "stress, poor sleep, a first massage.",
                        "Предлага се в 60 / 90 / 120 мин.", "Available in 60 / 90 / 120 min.",
                        "Бавни, плавни движения с лек натиск и ароматни масла. Целта е пълно отпускане на тялото и ума.",
                        "Slow, flowing strokes with light pressure and aromatic oils, aimed at deep relaxation of body and mind.",
                        "Успокоява нервната система\nПомага за по-добър сън\nСваля напрежението от ежедневието",
                        "Calms the nervous system\nSupports better sleep\nEases everyday tension",
                        "При стрес, умора и безсъние – или просто когато имате нужда от почивка.",
                        "For stress, tiredness and poor sleep – or simply when you need a break.",
                        null,
                        null,
                        List.of(MassageOption.ofDuration(60, 40))),

                new SeedMassage(3, "sports", "massage-sports.webp", MassageCategory.MASSAGE,
                        "Спортен масаж", "Sports massage",
                        "За тяло в движение.", "For a body in motion.",
                        "По-интензивни техники и разтягане преди или след натоварване. Ускорява възстановяването на мускулите.",
                        "More intensive techniques and stretching before or after exercise. Speeds up muscle recovery.",
                        "тренировки, състезания, мускулна треска.", "training, competitions, sore muscles.",
                        "Предлага се в 50 / 90 / 120 мин.", "Available in 50 / 90 / 120 min.",
                        "По-интензивен масаж с акцент върху натоварените мускули, съчетан с разтягане. Прави се преди или след тренировка и състезание.",
                        "A more intensive massage focused on worked muscles, combined with stretching – before or after training and competition.",
                        "Ускорява възстановяването\nНамалява мускулната треска\nПодобрява подвижността",
                        "Speeds up recovery\nReduces muscle soreness\nImproves mobility",
                        "Спортуващи – любители и професионалисти, и хора с физически труд.",
                        "Active people – amateur and professional athletes, and anyone with a physical job.",
                        null,
                        null,
                        List.of(MassageOption.ofDuration(50, 45))),

                new SeedMassage(4, "therapeutic", "massage-therapeutic.webp", MassageCategory.MASSAGE,
                        "Лечебен масаж", "Therapeutic massage",
                        "Дълбоко възстановяващ.", "Deeply restorative.",
                        "Насочен към конкретен проблем, с подхода на кинезитерапевт. Работя върху болезнените зони според състоянието ви.",
                        "Aimed at a specific problem, with a physiotherapist's approach. I work on the painful areas based on your condition.",
                        "болки в кръста, врата и раменете, схващания.", "lower back, neck and shoulder pain, stiffness.",
                        "Предлага се в 60 / 90 / 120 мин.", "Available in 60 / 90 / 120 min.",
                        "Масаж, насочен към конкретен проблем. Като кинезитерапевт първо преценявам състоянието ви и работя точно върху болезнените зони.",
                        "A massage aimed at a specific problem. As a physiotherapist I first assess your condition, then work precisely on the painful areas.",
                        "Облекчава болки в кръста, врата и раменете\nОсвобождава схващания и напрежение\nПодпомага възстановяването след травми",
                        "Relieves lower back, neck and shoulder pain\nReleases stiffness and tension\nSupports recovery after injuries",
                        "При остри и хронични болки и мускулни схващания.",
                        "Acute and chronic pain, and muscle stiffness.",
                        "При скорошна травма или заболяване първо се обадете, за да преценим дали масажът е подходящ.",
                        "With a recent injury or illness, please call first so we can check that massage is suitable.",
                        List.of(MassageOption.ofDuration(60, 45))),

                new SeedMassage(5, "deep-tissue", "massage-deep-tissue.webp", MassageCategory.MASSAGE,
                        "Дълбокотъканен масаж", "Deep tissue massage",
                        "Там, където напрежението е най-дълбоко.", "Where the tension runs deepest.",
                        "Бавен, силен натиск върху дълбоките мускулни слоеве. Освобождава хронично напрежение и „възли“.",
                        "Slow, firm pressure on the deeper muscle layers. Releases chronic tension and knots.",
                        "хронично напрежение, заседнала работа.", "chronic tension, desk work.",
                        "Предлага се в 50 / 90 / 120 мин.", "Available in 50 / 90 / 120 min.",
                        "Бавни движения със силен, дълбок натиск, които достигат до по-дълбоките мускулни слоеве и съединителната тъкан.",
                        "Slow strokes with firm, deep pressure that reach the deeper muscle layers and connective tissue.",
                        "Освобождава хронично напрежение и „възли“\nПодобрява подвижността\nОблекчава болки от дълго седене",
                        "Releases chronic tension and knots\nImproves mobility\nEases pain from long hours of sitting",
                        "При хронично напрежение и заседнала работа. Не е подходящ за първи масаж – натискът е силен.",
                        "Chronic tension and desk work. Not ideal as a first massage – the pressure is strong.",
                        null,
                        null,
                        List.of(MassageOption.ofDuration(50, 45))),

                new SeedMassage(6, "healing-touch", "massage-healing-touch.webp", MassageCategory.MASSAGE,
                        "Healing Touch масаж", "Healing Touch massage",
                        "Пълно отпускане.", "Complete relaxation.",
                        "Най-пълното преживяване – масаж на цялото тяло, съобразен с вашите нужди, без да бързаме.",
                        "The most complete experience – a full-body massage tailored to your needs, with no rush.",
                        "когато искате истинска почивка.", "when you want a real break.",
                        "Предлага се в 90 / 120 мин.", "Available in 90 / 120 min.",
                        "Моят най-пълен масаж – 90 минути за цялото тяло, в които съчетавам техниките според това, от което имате нужда в момента.",
                        "My most complete massage – 90 minutes for the whole body, combining techniques based on what you need right now.",
                        "Пълно отпускане на цялото тяло\nВнимание и към проблемните зони\nВреме само за вас, без да бързаме",
                        "Full-body relaxation\nAttention to problem areas too\nUnhurried time just for you",
                        "Когато искате истинска почивка – или подарък за някого.",
                        "When you want a real break – or a gift for someone.",
                        null,
                        null,
                        List.of(MassageOption.ofDuration(90, 65))),

                new SeedMassage(7, "partial", "massage-partial.webp", MassageCategory.MASSAGE,
                        "Частичен масаж", "Partial massage",
                        "Бързо облекчение.", "Quick relief.",
                        "Масаж на една зона – гръб, врат и рамене или крака.",
                        "A massage of one area – back, neck and shoulders, or legs.",
                        "една проблемна зона, малко свободно време.", "one problem area, little free time.",
                        "Продължителност 30 мин.", "Duration 30 min.",
                        "Масаж на една зона – гръб, врат и рамене или крака.",
                        "A massage of one area – back, neck and shoulders, or legs.",
                        "Бързо облекчение на напрегната зона\nУдобен в натоварен ден",
                        "Quick relief for a tense area\nFits into a busy day",
                        "Когато ви притеснява една зона или имате малко свободно време.",
                        "When one area bothers you, or you are short on time.",
                        null,
                        null,
                        List.of(MassageOption.ofDuration(30, 25))),

                new SeedMassage(8, "anti-cellulite", "massage-anti-cellulite.webp", MassageCategory.ANTI_CELLULITE,
                        "Антицелулитен масаж", "Anti-cellulite massage",
                        "За по-стегната кожа.", "For firmer skin.",
                        "Интензивен масаж на проблемните зони, който подобрява кръвообращението и тонуса на кожата.",
                        "An intensive massage of the problem areas that improves circulation and skin tone.",
                        "целулит, задържане на течности.", "cellulite, fluid retention.",
                        "Крака – €35 · Крака + гръб – €40", "Legs – €35 · Legs + back – €40",
                        "Интензивни техники върху проблемните зони, които подобряват кръвообращението и оттока на течности.",
                        "Intensive techniques on problem areas that boost circulation and fluid drainage.",
                        "Подобрява тонуса на кожата\nНамалява задържането на течности\nНай-добър ефект при курс от няколко процедури",
                        "Improves skin tone\nReduces fluid retention\nBest results as a course of several sessions",
                        "При целулит и задържане на течности.",
                        "Cellulite and fluid retention.",
                        null,
                        null,
                        List.of(MassageOption.ofLabel("крака", "legs", 35), MassageOption.ofLabel("крака + гръб", "legs + back", 40)))
        );
    }
}
