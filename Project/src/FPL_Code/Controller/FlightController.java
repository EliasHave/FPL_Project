package FPL_Code.Controller;

import FPL_Code.Model.FlightRequest;
import FPL_Code.Service.FlightPlanningService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Singleton luokka joka toimii sovelluksen "pääovena"
 * Ottaa vastaan pyynnöt selaimelta ja ohjaa ne FlightPlanningServicelle
 * Ei sisällä mitään ilmailuun liittyvää laskentaa
 */
@RestController
@RequestMapping("/api/flight")
public class FlightController {

    // "Pomo" joka orkestroi kaikki lennon suunnitteluun liittyvät toiminnot (sää, ilmatilat, NOTAMit, tekoäly jne.)
    private final FlightPlanningService flightPlanningService;

    // Yhteinen arkistokaappi valmiille HTML-suunnitelmille (Avain = UUID, Arvo = HTML)
    private final ConcurrentHashMap<String, String> valmiitSuunnitelmat = new ConcurrentHashMap<>();

    // Konstruktori-injektio (injektoidaan orkestroija pomo käytettäväksi, Spring Boot syöttää tämän automaattisesti)
    public FlightController(FlightPlanningService flightPlanningService) {
        this.flightPlanningService = flightPlanningService;
    }


    /**
     * REST API -endpoint, joka ohjaa lennon suunnittelupyynnön FlightPlanningServicelle.
     * FlightPlanningService hoitaa kaiken lennon suunnitteluun liittyvän logiikan (sää, ilmatilat, NOTAMit, tekoäly jne.)
     * FlightPlanningService palauttaa valmiin HTML-sivun merkkijonona, joka tallennetaan muistiin ja annetaan käyttäjälle URL:ina.
     * @param request FlightRequest olio joka sisältää kaikki lennon suunnitteluun tarvittavat tiedot (lähtö, kohde, lentokone, aikataulu jne.)
     * @return ResponseEntity<String> joka sisältää URL:n, johon käyttäjän tulee siirtyä nähdäksesi valmiin lennon suunnitelman.
     */
    @PostMapping("/suunnittele")
    public ResponseEntity<String> suunnitteleLento(@RequestBody FlightRequest request) {
        try {
            // 1. Kutsutaan "pomoa" (FlightPlanningService) joka hoitaa kaiken lennon suunnitteluun liittyvän logiikan
            // Palauttaa valmiin HTML-sivun merkkijonona.
            String valmisHtml = flightPlanningService.luoSuunnitelma(request);

            // 2. Luodaan uniikki ID tälle suunnitelmalle ja tallennetaan se muistiin
            String suunnitelmaId = UUID.randomUUID().toString();
            valmiitSuunnitelmat.put(suunnitelmaId, valmisHtml);

            // 3. Palautetaan JavaScriptille URL, johon sen pitää siirtyä
            String redirectUrl = "/api/flight/tulokset/" + suunnitelmaId;
            return ResponseEntity.ok(redirectUrl);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Virhe lennon suunnittelussa: " + e.getMessage());
        }
    }


    /**
     * REST API -endpoint, joka hakee valmiin lennon suunnitelman HTML-muodossa.
     * @param id id joka kertoo mikä suunnitelma näytetään (UUID)
     * @return ResponseEntity<String> joka sisältää valmiin HTML-sivun merkkijonona.
     */
    @GetMapping(value = "/tulokset/{id}", produces = "text/html;charset=UTF-8")
    public ResponseEntity<String> naytaTulos(@PathVariable String id) {
        String html = valmiitSuunnitelmat.get(id);
        if (html == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(html);
    }

}