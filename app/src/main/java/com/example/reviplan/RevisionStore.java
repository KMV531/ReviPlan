package com.example.reviplan;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;

import androidx.annotation.ArrayRes;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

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

    private final Resources ressources;
    private final SharedPreferences preferences;

    public RevisionStore(Context context) {
        this(context, context.getSharedPreferences(FICHIER, Context.MODE_PRIVATE));
    }

    /** Permet aux tests d'utiliser un autre fichier que celui de l'application. */
    RevisionStore(Context context, SharedPreferences preferences) {
        this.ressources = context.getResources();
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
        return preferences.getString(CLE_FAVORITE,
                ressources.getString(R.string.matiere_favorite_defaut));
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
    private List<Revision> exemples() {
        return new ArrayList<>(Arrays.asList(
                exemple(1, R.string.exemple_reseaux_titre, R.string.exemple_reseaux_matiere,
                        "2026-12-20", 45, R.array.exemple_reseaux_points),
                exemple(2, R.string.exemple_java_titre, R.string.exemple_java_matiere,
                        "2026-12-22", 60, R.array.exemple_java_points),
                exemple(3, R.string.exemple_maths_titre, R.string.exemple_maths_matiere,
                        "2026-12-24", 90, R.array.exemple_maths_points),
                exemple(4, R.string.exemple_android_titre, R.string.exemple_android_matiere,
                        "2026-12-26", 50, R.array.exemple_android_points),
                exemple(5, R.string.exemple_sql_titre, R.string.exemple_sql_matiere,
                        "2026-12-29", 40, R.array.exemple_sql_points)));
    }

    /** Crée une révision d'exemple à partir des textes de strings.xml. */
    private Revision exemple(long id, @StringRes int titre, @StringRes int matiere,
                             String dateLimite, int dureeMinutes, @ArrayRes int points) {
        return new Revision(id, ressources.getString(titre), ressources.getString(matiere),
                dateLimite, dureeMinutes, Arrays.asList(ressources.getStringArray(points)));
    }
}
