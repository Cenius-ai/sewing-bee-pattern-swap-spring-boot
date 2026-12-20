package swap.sewingbee.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import swap.sewingbee.domain.FabricBundle;
import swap.sewingbee.domain.FibreContent;
import swap.sewingbee.domain.GarmentType;
import swap.sewingbee.domain.ListingStatus;
import swap.sewingbee.domain.Meeting;
import swap.sewingbee.domain.Pattern;
import swap.sewingbee.domain.PatternCondition;
import swap.sewingbee.domain.Project;
import swap.sewingbee.domain.ProjectStatus;
import swap.sewingbee.domain.RequestStatus;
import swap.sewingbee.domain.RequestType;
import swap.sewingbee.domain.SwapRequest;
import swap.sewingbee.domain.User;
import swap.sewingbee.repository.FabricBundleRepository;
import swap.sewingbee.repository.MeetingRepository;
import swap.sewingbee.repository.PatternRepository;
import swap.sewingbee.repository.ProjectRepository;
import swap.sewingbee.repository.SwapRequestRepository;
import swap.sewingbee.repository.UserRepository;
import swap.sewingbee.service.SwatchHue;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Fills an empty database with a demo circle: six members (including the standard
 * demo login), thirteen patterns, eight fabric bundles, three monthly meetings,
 * their projects, and a spread of swap requests in every state.
 *
 * <p>Runs once, before the server accepts requests, and is skipped entirely when
 * members already exist — restarting never duplicates a row.
 */
@Component
public class SeedDataRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedDataRunner.class);

    private static final String DEMO_PASSWORD = "cenius";
    private static final String CIRCLE_PASSWORD = "sewingbee";

    private final UserRepository users;
    private final PatternRepository patterns;
    private final FabricBundleRepository bundles;
    private final SwapRequestRepository requests;
    private final MeetingRepository meetings;
    private final ProjectRepository projects;
    private final PasswordEncoder passwordEncoder;

    public SeedDataRunner(UserRepository users, PatternRepository patterns, FabricBundleRepository bundles,
                          SwapRequestRepository requests, MeetingRepository meetings, ProjectRepository projects,
                          PasswordEncoder passwordEncoder) {
        this.users = users;
        this.patterns = patterns;
        this.bundles = bundles;
        this.requests = requests;
        this.meetings = meetings;
        this.projects = projects;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    public void seedOnEmptyDatabase() {
        long existing = users.count();
        if (existing > 0) {
            log.info("Seed skipped: {} member(s) already in the database", existing);
            return;
        }
        log.info("Seeding the swap circle demo data");

        Map<String, User> circle = seedMembers();
        Map<String, Pattern> patternBook = seedPatterns(circle);
        Map<String, FabricBundle> bundleBook = seedBundles(circle);
        Map<String, Meeting> meetingBook = seedMeetings();
        seedProjects(circle, meetingBook);
        seedRequests(circle, patternBook, bundleBook);

        log.info("Seeded {} members, {} patterns, {} bundles, {} meetings, {} projects, {} requests",
                users.count(), patterns.count(), bundles.count(), meetings.count(), projects.count(),
                requests.count());
    }

    private Map<String, User> seedMembers() {
        // One hash per password keeps startup quick; every member still goes through BCrypt.
        String demoHash = passwordEncoder.encode(DEMO_PASSWORD);
        String circleHash = passwordEncoder.encode(CIRCLE_PASSWORD);
        Map<String, User> circle = new HashMap<>();
        circle.put("cenius", user("cenius@cenius.ai", "Cenius Demo", "Bristol", demoHash));
        circle.put("rosie", user("rosie.hallett@example.com", "Rosie Hallett", "Leeds", circleHash));
        circle.put("nadia", user("nadia.okonjo@example.com", "Nadia Okonjo", "Manchester", circleHash));
        circle.put("priya", user("priya.raman@example.com", "Priya Raman", "Edinburgh", circleHash));
        circle.put("tom", user("tom.whitlock@example.com", "Tom Whitlock", "Cardiff", circleHash));
        circle.put("imogen", user("imogen.field@example.com", "Imogen Field", "Norwich", circleHash));
        return circle;
    }

    private User user(String email, String displayName, String city, String passwordHash) {
        return users.save(new User(email, displayName, passwordHash, city));
    }

    private Map<String, Pattern> seedPatterns(Map<String, User> circle) {
        Map<String, Pattern> book = new HashMap<>();
        book.put("archer", pattern(circle.get("cenius"), "Grainline Archer shirt", "Grainline Studio",
                GarmentType.TOP, 6, 16, PatternCondition.GOOD,
                "My go-to shirt pattern, sized down for a closer fit. The envelope is a little soft but every "
                        + "piece is there, including the collar stand.",
                9, ListingStatus.AVAILABLE));
        book.put("trapeze", pattern(circle.get("cenius"), "Merchant & Mills Trapeze dress", "Merchant & Mills",
                GarmentType.DRESS, 8, 20, PatternCondition.LIKE_NEW,
                "Bought at the Knitting & Stitching Show and never cut. One-size trapeze with a gorgeous drape.",
                16, ListingStatus.AVAILABLE));
        book.put("sirocco", pattern(circle.get("cenius"), "Deer & Doe Sirocco jumpsuit", "Deer & Doe",
                GarmentType.OTHER, 6, 16, PatternCondition.GOOD,
                "Wide-leg jumpsuit with a tie waist. Made once in a 10, so the larger sizes are untouched.",
                23, ListingStatus.AVAILABLE));
        book.put("vogue", pattern(circle.get("rosie"), "Vogue V1732 wrap dress", "Vogue Patterns",
                GarmentType.DRESS, 10, 18, PatternCondition.LIKE_NEW,
                "Uncut and still in the envelope. I have made it twice and no longer need the pattern.",
                3, ListingStatus.AVAILABLE));
        book.put("sway", pattern(circle.get("rosie"), "Papercut Patterns Sway dress", "Papercut Patterns",
                GarmentType.DRESS, 6, 16, PatternCondition.WELL_LOVED,
                "Two versions on one envelope. Pieces are creased from storage but all present.",
                19, ListingStatus.AVAILABLE));
        book.put("myosotis", pattern(circle.get("nadia"), "Deer & Doe Myosotis dress", "Deer & Doe",
                GarmentType.DRESS, 8, 14, PatternCondition.GOOD,
                "Traced once in a 10, all sizes still in the envelope. Gathered bodice with a button placket.",
                6, ListingStatus.AVAILABLE));
        book.put("teddy", pattern(circle.get("nadia"), "Style Arc Teddy top", "Style Arc",
                GarmentType.TOP, 6, 18, PatternCondition.GOOD,
                "Printed copy plus the original sheet. Easy drop-shoulder top that works in a linen.",
                11, ListingStatus.AVAILABLE));
        book.put("coco", pattern(circle.get("priya"), "Tilly and the Buttons Coco", "Tilly and the Buttons",
                GarmentType.DRESS, 4, 12, PatternCondition.WELL_LOVED,
                "Well used at the fold lines and still complete. Makes a brilliant pinafore over a long sleeve.",
                14, ListingStatus.AVAILABLE));
        book.put("florence", pattern(circle.get("priya"), "Sew Over It Florence coat", "Sew Over It",
                GarmentType.COAT, 8, 18, PatternCondition.GOOD,
                "Full-length coat with a collar and welt pockets. A bigger project than I have time for now.",
                27, ListingStatus.AVAILABLE));
        book.put("pietra", pattern(circle.get("tom"), "Closet Core Pietra trousers", "Closet Core Patterns",
                GarmentType.TROUSER, 8, 18, PatternCondition.LIKE_NEW,
                "Cut in size 12 only; the other sizes are untouched. Elasticated waist with a straight leg.",
                30, ListingStatus.SWAPPED));
        book.put("burda", pattern(circle.get("tom"), "Burda 6846 skirt", "Burda",
                GarmentType.SKIRT, 10, 22, PatternCondition.WELL_LOVED,
                "A-line skirt with pockets, sizes 10 to 22 in one envelope. Heavily used tracing paper inside.",
                8, ListingStatus.AVAILABLE));
        book.put("harrison", pattern(circle.get("imogen"), "Cashmerette Harrison shirt", "Cashmerette",
                GarmentType.TOP, 12, 28, PatternCondition.LIKE_NEW,
                "Cup sizes C to H included, all in the envelope. Too big for me now after a fitting clinic win.",
                5, ListingStatus.AVAILABLE));
        book.put("kielo", pattern(circle.get("imogen"), "Named Kielo wrap dress", "Named Clothing",
                GarmentType.DRESS, 6, 14, PatternCondition.GOOD,
                "Beautiful drape on the tie ends, just not my shape. Traced in a 10.",
                21, ListingStatus.AVAILABLE));
        return book;
    }

    private Map<String, FabricBundle> seedBundles(Map<String, User> circle) {
        Map<String, FabricBundle> book = new HashMap<>();
        book.put("liberty", bundle(circle.get("cenius"), "Liberty cotton lawn scraps", FibreContent.COTTON,
                "Meadow floral", 9, "1.20",
                "Tiny florals in blues and greens — plenty for binding, doll clothes or pocket linings.",
                7, ListingStatus.AVAILABLE));
        book.put("linen", bundle(circle.get("rosie"), "Linen shirting offcuts", FibreContent.LINEN,
                "Pale oatmeal", 6, "2.40",
                "Left over from three shirts, every piece at least 30 cm wide. Softened by washing.",
                4, ListingStatus.AVAILABLE));
        book.put("wool", bundle(circle.get("priya"), "Wool suiting remnants", FibreContent.WOOL,
                "Charcoal", 4, "1.80",
                "Tailoring scraps from a winter coat — ideal for welts, facings and patch pockets.",
                13, ListingStatus.AVAILABLE));
        book.put("silkRose", bundle(circle.get("nadia"), "Silk habotai pieces", FibreContent.SILK,
                "Dusty rose", 5, "1.50",
                "Lining-weight silk, a little creased from the stash box. Wonderful for scarves.",
                17, ListingStatus.AVAILABLE));
        book.put("jersey", bundle(circle.get("tom"), "Jersey knit bundle", FibreContent.BLEND,
                "Navy marl", 7, "3.10",
                "Stretch jersey for tees; one piece is long enough for a whole top on its own.",
                10, ListingStatus.AVAILABLE));
        book.put("noil", bundle(circle.get("imogen"), "Raw silk noil offcuts", FibreContent.SILK,
                "Ochre", 3, "0.90",
                "Textured noil left from a jacket. Small pieces, good for covered buttons and trim.",
                25, ListingStatus.AVAILABLE));
        book.put("cord", bundle(circle.get("rosie"), "Needlecord pieces", FibreContent.COTTON,
                "Mustard", 8, "2.70",
                "Wide-wale corduroy for pinafores and bags. Some lengths still have the selvedge.",
                15, ListingStatus.AVAILABLE));
        book.put("lining", bundle(circle.get("priya"), "Polyester lining remnants", FibreContent.SYNTHETIC,
                "Black", 12, "4.20",
                "Lining offcuts from a run of coats, all usable lengths. Takes a press beautifully.",
                22, ListingStatus.AVAILABLE));
        return book;
    }

    private Map<String, Meeting> seedMeetings() {
        LocalDate today = LocalDate.now();
        LocalDate next = upcomingTwelfth(today);
        Map<String, Meeting> book = new HashMap<>();
        book.put("previous", meetings.save(new Meeting(
                "Bee meeting — Tailoring a lined waistcoat",
                "Tailoring: canvassed fronts and bagged-out linings",
                "Rosie Hallett",
                "Leeds School of Sewing, Unit 4 Marsh Lane",
                next.minusMonths(2),
                "A full Saturday on waistcoats: we bagged out the lining, pressed the fronts with a clapper and "
                        + "talked through when a canvassed front is worth the extra hours.")));
        book.put("next", meetings.save(new Meeting(
                "Bee meeting — French seams & rolled hems",
                "Finishing: French seams, rolled hems and bias binding",
                "Nadia Okonjo",
                "Manchester Sewing Room, Northern Quarter",
                next,
                "Bring a fine fabric you are scared of. We will practise French seams on lawn, roll hems by "
                        + "machine and by hand, and cut our own bias strips.")));
        book.put("following", meetings.save(new Meeting(
                "Bee meeting — Pattern fitting clinic",
                "Fitting: tissue fitting and the four common adjustments",
                "Priya Raman",
                "Edinburgh Stitchery, Leith Walk",
                next.plusMonths(1),
                "An open clinic: bring a traced pattern and a toile if you have one. We will work through a "
                        + "full bust adjustment, a sway back and sloping shoulders.")));
        return book;
    }

    private void seedProjects(Map<String, User> circle, Map<String, Meeting> meetingBook) {
        project(circle.get("rosie"), meetingBook.get("previous"), "Navy wool waistcoat", "Vogue V8987 waistcoat",
                "Bagged-out lining, horn buttons. Finished the night before, naturally.", ProjectStatus.FINISHED, 40);
        project(circle.get("priya"), meetingBook.get("previous"), "Lined linen waistcoat",
                "Merchant & Mills Strand waistcoat", "Linen from a remnant bundle, lined in cotton poplin.",
                ProjectStatus.FINISHED, 38);
        project(circle.get("tom"), meetingBook.get("previous"), "Charcoal waistcoat with welts",
                "McCalls M7989", "Still needs the welt pockets — bringing it for a second opinion.",
                ProjectStatus.IN_PROGRESS, 36);

        project(circle.get("cenius"), meetingBook.get("next"), "Liberty lawn camisole",
                "Tilly and the Buttons Fifi camisole", "Cut from the meadow floral scraps. Practising a rolled hem on "
                        + "the bias facing.", ProjectStatus.IN_PROGRESS, 5);
        project(circle.get("cenius"), meetingBook.get("next"), "Rolled-hem silk scarf",
                "Self-drafted", "A long narrow scarf in the dusty rose habotai — a two-evening project.",
                ProjectStatus.PLANNING, 3);
        project(circle.get("nadia"), meetingBook.get("next"), "French-seamed linen top", "Style Arc Teddy top",
                "Oatmeal linen, every seam French. Hoping to finish the neckline before the meeting.",
                ProjectStatus.IN_PROGRESS, 6);
        project(circle.get("imogen"), meetingBook.get("next"), "Bias-bound silk dress", "Named Kielo wrap dress",
                "Binding the whole armhole with self-fabric bias. Nervous about the curve.",
                ProjectStatus.PLANNING, 2);

        project(circle.get("tom"), meetingBook.get("following"), "Tissue-fitted shirt toile",
                "Grainline Archer shirt", "A toile in cheap cotton to sort out the shoulders before cutting the good stuff.",
                ProjectStatus.PLANNING, 1);
        project(circle.get("rosie"), meetingBook.get("following"), "Mustard corduroy pinafore",
                "Tilly and the Buttons Coco", "The needlecord bundle, if nobody claims it first.",
                ProjectStatus.PLANNING, 1);
    }

    private void seedRequests(Map<String, User> circle, Map<String, Pattern> patternBook,
                              Map<String, FabricBundle> bundleBook) {
        Instant now = Instant.now();
        // Two members after the same shirt: accepting one auto-declines the other.
        request(RequestType.PATTERN, patternBook.get("archer").getId(), circle.get("rosie"), circle.get("cenius"),
                "I would love this for my son — happy to swap you my Sway dress if you are interested.",
                RequestStatus.PENDING, now.minus(Duration.ofDays(2)), null);
        request(RequestType.PATTERN, patternBook.get("archer").getId(), circle.get("tom"), circle.get("cenius"),
                "Could trade a bundle of navy jersey for it if you would rather have fabric.",
                RequestStatus.PENDING, now.minus(Duration.ofDays(1)), null);
        request(RequestType.PATTERN, patternBook.get("teddy").getId(), circle.get("cenius"), circle.get("nadia"),
                "Would love to try this in a 12. I have a Liberty lawn bundle if you would prefer fabric.",
                RequestStatus.PENDING, now.minus(Duration.ofDays(3)), null);
        request(RequestType.FABRIC, bundleBook.get("liberty").getId(), circle.get("nadia"), circle.get("cenius"),
                "Those florals would be exactly right for doll clothes — is the bundle still going?",
                RequestStatus.PENDING, now.minus(Duration.ofHours(4)), null);
        request(RequestType.PATTERN, patternBook.get("pietra").getId(), circle.get("cenius"), circle.get("tom"),
                "Been looking for this one for ages, thank you for listing it.",
                RequestStatus.ACCEPTED, now.minus(Duration.ofDays(12)), now.minus(Duration.ofDays(10)));
        request(RequestType.PATTERN, patternBook.get("trapeze").getId(), circle.get("priya"), circle.get("cenius"),
                "Is the Trapeze dress still available? I have a coat pattern I could swap.",
                RequestStatus.DECLINED, now.minus(Duration.ofDays(20)), now.minus(Duration.ofDays(18)));
        request(RequestType.PATTERN, patternBook.get("kielo").getId(), circle.get("cenius"), circle.get("imogen"),
                "Would you consider a swap for my Cashmerette Harrison shirt?",
                RequestStatus.WITHDRAWN, now.minus(Duration.ofDays(25)), now.minus(Duration.ofDays(24)));
    }

    // --- small helpers kept together so each step above reads as data, not plumbing ---

    private Pattern pattern(User owner, String title, String designer, GarmentType garmentType, int sizeFrom,
                            int sizeTo, PatternCondition condition, String description, int daysAgo,
                            ListingStatus status) {
        Pattern pattern = new Pattern(title, owner);
        pattern.setDesigner(designer);
        pattern.setGarmentType(garmentType);
        pattern.setSizeFrom(sizeFrom);
        pattern.setSizeTo(sizeTo);
        pattern.setCondition(condition);
        pattern.setDescription(description);
        pattern.setCoverHue(SwatchHue.hueFor(title));
        pattern.setStatus(status);
        pattern.setCreatedAt(Instant.now().minus(Duration.ofDays(daysAgo)));
        return patterns.save(pattern);
    }

    private FabricBundle bundle(User owner, String title, FibreContent fibre, String colour, int pieces,
                                String metres, String description, int daysAgo, ListingStatus status) {
        FabricBundle bundle = new FabricBundle(title, owner);
        bundle.setFibreContent(fibre);
        bundle.setDominantColour(colour);
        bundle.setPieceCount(pieces);
        bundle.setTotalLengthMetres(new BigDecimal(metres));
        bundle.setDescription(description);
        bundle.setCoverHue(SwatchHue.hueFor(title));
        bundle.setStatus(status);
        bundle.setCreatedAt(Instant.now().minus(Duration.ofDays(daysAgo)));
        return bundles.save(bundle);
    }

    private void project(User member, Meeting meeting, String title, String patternUsed, String notes,
                         ProjectStatus status, int daysAgo) {
        Project project = new Project(title, meeting, member);
        project.setPatternUsed(patternUsed);
        project.setNotes(notes);
        project.setStatus(status);
        projects.save(project);
    }

    private void request(RequestType type, Long listingId, User requester, User owner, String note,
                         RequestStatus status, Instant createdAt, Instant respondedAt) {
        SwapRequest request = new SwapRequest(type, listingId, requester, owner, note);
        request.setStatus(status);
        request.setCreatedAt(createdAt);
        request.setRespondedAt(respondedAt);
        requests.save(request);
    }

    private static LocalDate upcomingTwelfth(LocalDate today) {
        LocalDate candidate = today.withDayOfMonth(Math.min(12, today.lengthOfMonth()));
        while (candidate.isBefore(today)) {
            LocalDate nextMonth = candidate.plusMonths(1);
            candidate = nextMonth.withDayOfMonth(Math.min(12, nextMonth.lengthOfMonth()));
        }
        return candidate;
    }
}
