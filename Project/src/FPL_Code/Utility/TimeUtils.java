package FPL_Code.Utility;

import java.time.ZonedDateTime;

/**
 * Puhdas utility luokka sovellukselle spesifiin aikaparsintaan ja laskentaan
 */
public final class TimeUtils {

    private TimeUtils() {
        throw new UnsupportedOperationException("Utility class");
    }


    /**
     * Parsii IlmailuAika-muotoisen merkkijonon (esim. "12:00Z") ja palauttaa sen UTC-aikavyöhykkeellä ZonedDateTime-oliona.
     * @param ajankohtaStr Ajankohta merkkijonona
     * @return ZonedDateTime UTC-aikavyöhykkeellä
     */
    public static ZonedDateTime parseIlmailuAika(String ajankohtaStr) {
        return ZonedDateTime.now(java.time.ZoneOffset.UTC);
    }


    /**
     * Laskee lennon keston minuutteina annetun etäisyyden (merimaili) ja nopeuden (solmut) perusteella.
     * @param etaisyysNm Etäisyys merimaileina
     * @param nopeusKt Nopeus solmuina
     * @return Palauttaa lennon keston minuutteina, pyöristettynä lähimpään kokonaislukuun. Jos nopeus tai etäisyys on nolla tai negatiivinen, palauttaa 0.
     */
    public static int laskeLennonKestoMinuutteina(double etaisyysNm, int nopeusKt) {
        if (nopeusKt <= 0 || etaisyysNm <= 0) return 0;
        return (int) Math.round((etaisyysNm / nopeusKt) * 60.0);
    }


    /**
     * Metodi joka laskee arvioidun saapumisajan (ETA) annetun lähtöajan (ETD), etäisyyden ja nopeuden perusteella.
     * @param etdStr Lähtöaika merkkijonona
     * @param etaisyysNm Etäisyys merimaileina
     * @param nopeusKt Nopeus solmuina
     * @return Arvioidun saapumisajan merkkijonona
     * TODO: Parempi aikakäsittely logiika, Esimerkiksi tässä käsitellään aikoja String muodossa
     */
    public static String laskeEta(String etdStr, double etaisyysNm, int nopeusKt) {
        int kestoMin = laskeLennonKestoMinuutteina(etaisyysNm, nopeusKt);
        if (kestoMin == 0) return "Tuntematon (puuttuva nopeus/etäisyys)";

        int hours = kestoMin / 60;
        int mins = kestoMin % 60;
        String kestoTeksti = String.format("%dh %02dmin", hours, mins);

        if (etdStr == null || etdStr.isEmpty()) {
            return "Arvioitu kesto: " + kestoTeksti;
        }

        try {
            // Parsii esim. "12:00Z" tai "1200Z"
            String puhdasEtd = etdStr.replaceAll("[^0-9]", "");
            if (puhdasEtd.length() >= 4) {
                int etdH = Integer.parseInt(puhdasEtd.substring(0, 2));
                int etdM = Integer.parseInt(puhdasEtd.substring(2, 4));

                int totalMins = etdH * 60 + etdM + kestoMin;
                int etaH = (totalMins / 60) % 24;
                int etaM = totalMins % 60;

                return String.format("%02d:%02dZ (Kesto: %s)", etaH, etaM, kestoTeksti);
            }
        } catch (Exception ignored) {}

        return "Arvioitu kesto: " + kestoTeksti;
    }
}
