package FPL_Code.Service.AviationData;

import FPL_Code.Model.Feature;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * PACKAGE-PRIVATE CACHE: Vain AviationDataService voi käyttää tätä!
 * Säilyttää kaikki maailman (tai valitut softan hakemat) lentokentät valmiiksi esikarsitussa muodossa.
 */
@Component
class AirportCache {

    // Lentokentät säilytetään kahdessa muodossa:
    // 1) Map jossa avaimena ICAO koodi ja arvona Feature olio. Tämä mahdollistaa nopean haun ICAO koodilla.
    // 2) List jossa kaikki lentokentät.
    // TODO: Rendundanttia?
    private final Map<String, Feature> lentokentatMap = new HashMap<>();
    private final List<Feature> lentokentat = new ArrayList<>();

    /**
     * Metodi joka karsii Lentokentiltä (Feature olio) turhat tiedot pois ja lisää ne cacheen
     * @param raakaDataEra Karsimaton Feature lista joka sisältää tietyn erän Lentokenttiä
     */
    void lisaaJaKarsiLentokentat(List<Feature> raakaDataEra) {
        for (Feature f : raakaDataEra) {
            Feature karsittu = f.karsiLentokentanProperties();
            lentokentat.add(karsittu);

            String icao = karsittu.properties.path("icaoCode").asText("").trim().toUpperCase();
            if (!icao.isEmpty()) {
                lentokentatMap.put(icao, karsittu);
            }
        }
    }

    /**
     * Metodi joka tyhjentää vanhat lentokentät
     */
    void tyhjennaVanhat() {
        lentokentatMap.clear();
        lentokentat.clear();
    }


    /**
     * Metodi joka hakee lentokentän (Feature olio) kentän ICAO koodilla.
     * Jos ei kenttää löydy niin palauttaa null
     * @param icao Kentän kansainvälinen ICAO koodi (esim. EFHK)
     * @return Palauttaa ICAO koodia vastaavan lentokentän (Feature olio) jos sellainen löytyy, muuten null
     */
    Feature haeIcaolla(String icao) {
        return lentokentatMap.get(icao.toUpperCase());
    }


    // Antaa Päällikölle kopion valmiiksi karsitusta datasta
    List<Feature> getKaikkiLentokentat() {
        return lentokentat;
    }
}