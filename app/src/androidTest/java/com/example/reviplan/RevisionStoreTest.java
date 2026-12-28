package com.example.reviplan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.List;

@RunWith(AndroidJUnit4.class)
public class RevisionStoreTest {

    /** Fichier séparé, pour ne pas toucher aux données de l'application. */
    private SharedPreferences preferences;
    private Context context;

    @Before
    public void preparer() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        preferences = context.getSharedPreferences("reviplan_test", Context.MODE_PRIVATE);
        preferences.edit().clear().commit();
    }

    @After
    public void nettoyer() {
        preferences.edit().clear().commit();
    }

    @Test
    public void premierLancement_afficheLesExemples() {
        RevisionStore store = new RevisionStore(context, preferences);
        assertEquals(5, store.getRevisions().size());
        assertEquals("Informatique (Réseaux)", store.getMatiereFavorite());

        Revision android = store.getRevision(4);
        assertEquals("Architecture Android & Activities", android.getTitre());
        assertEquals("Mobilité", android.getMatiere());
        assertEquals(4, android.getPoints().size());
        assertEquals("Cycle de vie d'une Activity", android.getPoints().get(0));
    }

    @Test
    public void ajout_estRelu_etTrieParDate() {
        long id = new RevisionStore(context, preferences).ajouter(
                "Tests \"unitaires\"", "Java", "2026-12-23", 60, Arrays.asList("JUnit", "Mocks")).getId();

        RevisionStore relu = new RevisionStore(context, preferences);
        List<Revision> revisions = relu.getRevisions();
        assertEquals(6, revisions.size());
        assertEquals(id, revisions.get(2).getId());

        Revision revision = relu.getRevision(id);
        assertEquals("Tests \"unitaires\"", revision.getTitre());
        assertEquals("Java", revision.getMatiere());
        assertEquals("2026-12-23", revision.getDateLimite());
        assertEquals(60, revision.getDureeMinutes());
        assertEquals(Arrays.asList("JUnit", "Mocks"), revision.getPoints());
    }

    @Test
    public void idInconnu_renvoieNull() {
        assertNull(new RevisionStore(context, preferences).getRevision(999));
    }

    @Test
    public void suppression_retireSeulementLaRevisionChoisie() {
        new RevisionStore(context, preferences).supprimer(2);

        RevisionStore relu = new RevisionStore(context, preferences);
        assertEquals(4, relu.getRevisions().size());
        assertNull(relu.getRevision(2));
    }

    @Test
    public void suppressionDeTout_neFaitPasRevenirLesExemples() {
        RevisionStore store = new RevisionStore(context, preferences);
        for (Revision revision : store.getRevisions()) {
            store.supprimer(revision.getId());
        }
        assertEquals(0, new RevisionStore(context, preferences).getRevisions().size());
    }

    @Test
    public void suppression_idInconnu_neChangeRien() {
        RevisionStore store = new RevisionStore(context, preferences);
        store.supprimer(999);
        assertEquals(5, store.getRevisions().size());
    }

    @Test
    public void matiereFavorite_estRelue() {
        new RevisionStore(context, preferences).setMatiereFavorite("Java");
        assertEquals("Java", new RevisionStore(context, preferences).getMatiereFavorite());
    }
}
