package ma.emsi.abidi.tp2tests;

import ma.emsi.abidi.tp2tests.outil.meteo.MeteoTool;

public class TestMeteo {

    public static void main(String[] args) {
        MeteoTool outil = new MeteoTool();

        // Rabat : latitude 34.02, longitude -6.84
        double lat = 34.02;
        double lon = -6.84;

        System.out.println("Pluie prévue dans les 3 prochains jours : "
                + outil.isPluiePrevue(lat, lon, 0, 3));
        System.out.println("Pluie prévue demain seulement : "
                + outil.isPluiePrevue(lat, lon, 1, 1));
        System.out.println("Pluie prévue dans 5 jours, pendant 2 jours : "
                + outil.isPluiePrevue(lat, lon, 5, 2));
    }
}