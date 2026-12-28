package com.example.reviplan;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Une révision à faire. Un objet Revision ne change plus après sa création. */
public class Revision {

    /** Format de stockage : trier ces textes revient à trier les dates. */
    private static final String FORMAT_STOCKAGE = "yyyy-MM-dd";

    private final long id;
    private final String titre;
    private final String matiere;
    private final String dateLimite;
    private final int dureeMinutes;
    private final List<String> points;

    /** @param dateLimite date au format yyyy-MM-dd */
    public Revision(long id, String titre, String matiere, String dateLimite,
                    int dureeMinutes, List<String> points) {
        this.id = id;
        this.titre = titre;
        this.matiere = matiere;
        this.dateLimite = dateLimite;
        this.dureeMinutes = dureeMinutes;
        this.points = Collections.unmodifiableList(new ArrayList<>(points));
    }

    public long getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public String getMatiere() {
        return matiere;
    }

    public String getDateLimite() {
        return dateLimite;
    }

    public int getDureeMinutes() {
        return dureeMinutes;
    }

    public List<String> getPoints() {
        return points;
    }

    /** Exemple : 20/12/2026 */
    public String getDateCourte() {
        return formater("dd/MM/yyyy");
    }

    /** Exemple : 20 déc. 2026 */
    public String getDateLongue() {
        return formater("d MMM yyyy");
    }

    private String formater(String format) {
        try {
            Date date = new SimpleDateFormat(FORMAT_STOCKAGE, Locale.US).parse(dateLimite);
            return new SimpleDateFormat(format, Locale.FRENCH).format(date);
        } catch (ParseException e) {
            throw new IllegalStateException("Date invalide : " + dateLimite, e);
        }
    }

    /** Transforme les notes saisies en points clés : un point par ligne non vide. */
    public static List<String> notesEnPoints(String notes) {
        List<String> points = new ArrayList<>();
        for (String ligne : notes.split("\\r?\\n")) {
            String point = ligne.trim();
            if (!point.isEmpty()) {
                points.add(point);
            }
        }
        return points;
    }
}
