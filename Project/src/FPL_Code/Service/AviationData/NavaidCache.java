package FPL_Code.Service.AviationData;

import FPL_Code.Model.Feature;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * PACKAGE-PRIVATE CACHE: Vain AviationDataService voi käyttää tätä!
 * Säilyttää kaikki maailman (tai valitut softan hakemat) navaidit valmiiksi esikarsitussa muodossa.
 */
@Component
class NavaidCache {

    private final List<Feature> navaidit = new ArrayList<>();

    /**
     * Metodi joka karsii Navaideilta (Feature olio) turhat tiedot pois
     * Lisää kyseisen erän karsituna cacheen
     * @param raakaDataEra Karsimaton Feature lista joka sisältää tietyn erän Navaideja
     */
    void lisaaJaKarsiNavaidit(List<Feature> raakaDataEra) {
        for (Feature f : raakaDataEra) {
            // Karsitaan heti, vain olennainen jää muistiin!
            navaidit.add(f.karsiNavaidinProperties());
        }
    }

    /**
     * Metodi joka tyhjentää vanhat navaidit
     */
    void tyhjennaVanhat() {
        navaidit.clear();
    }


    List<Feature> getKaikkiNavaidit(){ return navaidit; }
}