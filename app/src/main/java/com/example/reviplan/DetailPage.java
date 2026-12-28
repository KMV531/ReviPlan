package com.example.reviplan;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;
import java.util.Locale;

public class DetailPage extends AppCompatActivity {

    /** Identifiant (long) de la révision à afficher. */
    public static final String EXTRA_REVISION_ID = "com.example.reviplan.REVISION_ID";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_detail_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        RevisionStore store = new RevisionStore(this);
        Revision revision = store.getRevision(getIntent().getLongExtra(EXTRA_REVISION_ID, -1));
        if (revision == null) {
            finish();
            return;
        }

        afficher(revision);

        findViewById(R.id.btnRetour).setOnClickListener(v -> finish());
        findViewById(R.id.btnRetourListe).setOnClickListener(v -> finish());
        findViewById(R.id.btnSupprimer).setOnClickListener(
                v -> confirmerSuppression(store, revision));
        findViewById(R.id.btnFavorite).setOnClickListener(v -> {
            store.setMatiereFavorite(revision.getMatiere());
            finish();
        });
    }

    private void confirmerSuppression(RevisionStore store, Revision revision) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.titre_confirmer_suppression)
                .setMessage(getString(R.string.message_confirmer_suppression, revision.getTitre()))
                .setNegativeButton(R.string.action_annuler, null)
                .setPositiveButton(R.string.action_supprimer, (dialogue, bouton) -> {
                    store.supprimer(revision.getId());
                    finish();
                })
                .show();
    }

    private void afficher(Revision revision) {
        TextView tvTitre = findViewById(R.id.tvTitre);
        TextView tvMatiere = findViewById(R.id.tvMatiere);
        TextView tvDate = findViewById(R.id.tvDate);
        TextView tvDuree = findViewById(R.id.tvDuree);
        MaterialButton btnFavorite = findViewById(R.id.btnFavorite);

        tvTitre.setText(revision.getTitre());
        tvMatiere.setText(revision.getMatiere());
        tvDate.setText(revision.getDateLongue());
        tvDuree.setText(getString(R.string.format_duree, revision.getDureeMinutes()));
        btnFavorite.setText(getString(R.string.action_definir_favorite, revision.getMatiere()));
        afficherPoints(revision.getPoints());
    }

    private void afficherPoints(List<String> points) {
        LinearLayout llPoints = findViewById(R.id.llPoints);
        for (int i = 0; i < points.size(); i++) {
            View ligne = LayoutInflater.from(this).inflate(R.layout.item_point, llPoints, false);
            TextView tvNumero = ligne.findViewById(R.id.tvNumero);
            TextView tvPoint = ligne.findViewById(R.id.tvPoint);
            tvNumero.setText(String.format(Locale.FRENCH, "%02d", i + 1));
            tvPoint.setText(points.get(i));
            llPoints.addView(ligne);
        }
    }
}