package FPL_Code.Service.AviationData;

import FPL_Code.Model.Feature;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;


/**
 * PACKAGE-PRIVATE CACHE: Vain AviationDataService voi käyttää tätä!
 * Säilyttää kaikki maailman (tai valitut softan hakemat) ilmatilat
 */
@Component
class AirspaceCache {

    private final List<Feature> ilmatilat = new ArrayList<>();

    /**
     * Metodi joka karsii ilmatiloilta (Feature olio) turhat tiedot pois.
     * Karsitut ilmatilat lisätään cacheen
     * @param raakaDataEra Karsimaton Feature lista joka sisältää tietyn erän ilmatiloja
     */
    void lisaaJaKarsiIlmatilat(List<Feature> raakaDataEra) {
        for (Feature f : raakaDataEra) {
            // Karsitaan heti, vain olennainen jää muistiin!
            ilmatilat.add(f.karsiIlmatilanProperties());
        }
    }

    /**
     * Metodi joka tyhjentää vanhat ilmatilat
     */
    void tyhjennaVanhat() {
        ilmatilat.clear();
    }


    List<Feature> getKaikkiIlmatilat() {
        return ilmatilat;
    }
}
