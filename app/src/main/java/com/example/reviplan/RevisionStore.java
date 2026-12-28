package com.example.reviplan;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Enregistre les révisions (en JSON) et la matière favorite dans les SharedPreferences. */
public class RevisionStore {

    private static final String FICHIER = "reviplan";
    private static final String CLE_REVISIONS = "revisions";
    private static final String CLE_FAVORITE = "matiere_favorite";
    private static final String FAVORITE_PAR_DEFAUT = "Informatique (Réseaux)";

    private final SharedPreferences preferences;

    public RevisionStore(Context context) {
        this(context.getSharedPreferences(FICHIER, Context.MODE_PRIVATE));
    }

    /** Permet aux tests d'utiliser un autre fichier que celui de l'application. */
    RevisionStore(SharedPreferences preferences) {
        this.preferences = preferences;
    }

    /** Renvoie les révisions, de la date limite la plus proche à la plus lointaine. */
    public List<Revision> getRevisions() {
        String json = preferences.getString(CLE_REVISIONS, null);
        List<Revision> revisions = json == null ? exemples() : depuisJson(json);
        revisions.sort((a, b) -> a.getDateLimite().compareTo(b.getDateLimite()));
        return revisions;
    }

    @Nullable
    public Revision getRevision(long id) {
        for (Revision revision : getRevisions()) {
            if (revision.getId() == id) {
                return revision;
            }
        }
        return null;
    }

    /** @param dateLimite date au format yyyy-MM-dd */
    public Revision ajouter(String titre, String matiere, String dateLimite,
                            int dureeMinutes, List<String> points) {
        List<Revision> revisions = getRevisions();
        long id = 1;
        for (Revision revision : revisions) {
            id = Math.max(id, revision.getId() + 1);
        }
        Revision nouvelle = new Revision(id, titre, matiere, dateLimite, dureeMinutes, points);
        revisions.add(nouvelle);
        enregistrer(revisions);
        return nouvelle;
    }

    /** Supprime la révision. Ne fait rien si l'identifiant est inconnu. */
    public void supprimer(long id) {
        List<Revision> revisions = getRevisions();
        if (revisions.removeIf(revision -> revision.getId() == id)) {
            enregistrer(revisions);
        }
    }

    private void enregistrer(List<Revision> revisions) {
        preferences.edit().putString(CLE_REVISIONS, versJson(revisions)).apply();
    }

    public String getMatiereFavorite() {
        return preferences.getString(CLE_FAVORITE, FAVORITE_PAR_DEFAUT);
    }

    public void setMatiereFavorite(String matiere) {
        preferences.edit().putString(CLE_FAVORITE, matiere).apply();
    }

    private static String versJson(List<Revision> revisions) {
        try {
            JSONArray tableau = new JSONArray();
            for (Revision revision : revisions) {
                tableau.put(new JSONObject()
                        .put("id", revision.getId())
                        .put("titre", revision.getTitre())
                        .put("matiere", revision.getMatiere())
                        .put("dateLimite", revision.getDateLimite())
                        .put("dureeMinutes", revision.getDureeMinutes())
                        .put("points", new JSONArray(revision.getPoints())));
            }
            return tableau.toString();
        } catch (JSONException e) {
            throw new IllegalStateException("Impossible d'enregistrer les révisions", e);
        }
    }

    private static List<Revision> depuisJson(String json) {
        try {
            List<Revision> revisions = new ArrayList<>();
            JSONArray tableau = new JSONArray(json);
            for (int i = 0; i < tableau.length(); i++) {
                JSONObject objet = tableau.getJSONObject(i);
                JSONArray pointsJson = objet.getJSONArray("points");
                List<String> points = new ArrayList<>();
                for (int j = 0; j < pointsJson.length(); j++) {
                    points.add(pointsJson.getString(j));
                }
                revisions.add(new Revision(
                        objet.getLong("id"),
                        objet.getString("titre"),
                        objet.getString("matiere"),
                        objet.getString("dateLimite"),
                        objet.getInt("dureeMinutes"),
                        points));
            }
            return revisions;
        } catch (JSONException e) {
            throw new IllegalStateException("Révisions enregistrées illisibles", e);
        }
    }

    /** Révisions affichées tant que l'utilisateur n'a rien ajouté ni supprimé. */
    private static List<Revision> exemples() {
        return new ArrayList<>(Arrays.asList(
                new Revision(1, "Chapitre 3 - Réseaux & TCP/IP", "Réseaux", "2026-12-20", 45,
                        Arrays.asList(
                                "Modèle OSI vs TCP/IP (4 couches)",
                                "Adressage IPv4 et masques de sous-réseau",
                                "Protocoles TCP, UDP, et poignée de main à 3 voies",
                                "Exercice pratique de routage")),
                new Revision(2, "POO & Héritage en Java", "Java", "2026-12-22", 60,
                        Arrays.asList(
                                "Classes, objets et encapsulation",
                                "Héritage et mot-clé super",
                                "Polymorphisme et redéfinition de méthodes",
                                "Classes abstraites et interfaces")),
                new Revision(3, "Algèbres de Boole & Matrices", "Mathématiques", "2026-12-24", 90,
                        Arrays.asList(
                                "Opérateurs ET, OU, NON et tables de vérité",
                                "Lois de De Morgan et simplification",
                                "Produit de matrices",
                                "Déterminant et matrice inverse")),
                new Revision(4, "Architecture Android & Activities", "Mobilité", "2026-12-26", 50,
                        Arrays.asList(
                                "Cycle de vie d'une Activity",
                                "Navigation avec les Intents",
                                "Layouts XML et ressources",
                                "Rôle du fichier AndroidManifest")),
                new Revision(5, "Base de données SQL - Jointures", "BDD", "2026-12-29", 40,
                        Arrays.asList(
                                "Clés primaires et clés étrangères",
                                "INNER JOIN",
                                "LEFT JOIN et RIGHT JOIN",
                                "Jointures sur plusieurs tables"))));
    }
}
