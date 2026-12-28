package com.example.reviplan;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class NewRevision extends AppCompatActivity {

    private static final String ETAT_DATE = "date_limite";

    private EditText etTache;
    private EditText etMatiere;
    private EditText etDate;
    private EditText etDuree;
    private EditText etDescription;
    private TextView tvErreur;

    /** Date choisie au format yyyy-MM-dd, ou null si aucune date n'est choisie. */
    private String dateLimite;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_new_revision);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etTache = findViewById(R.id.etTache);
        etMatiere = findViewById(R.id.etMatiere);
        etDate = findViewById(R.id.etDate);
        etDuree = findViewById(R.id.etDuree);
        etDescription = findViewById(R.id.etDescription);
        tvErreur = findViewById(R.id.tvErreur);

        if (savedInstanceState != null) {
            dateLimite = savedInstanceState.getString(ETAT_DATE);
        }

        etDate.setOnClickListener(v -> choisirDate());
        findViewById(R.id.btnRetour).setOnClickListener(v -> finish());
        findViewById(R.id.btnEnregistrer).setOnClickListener(v -> enregistrer());
    }

    /** Conserve la date choisie si l'écran est recréé (rotation, par exemple). */
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(ETAT_DATE, dateLimite);
    }

    private void choisirDate() {
        Calendar calendrier = Calendar.getInstance();
        if (dateLimite != null) {
            String[] parties = dateLimite.split("-");
            calendrier.set(Integer.parseInt(parties[0]),
                    Integer.parseInt(parties[1]) - 1,
                    Integer.parseInt(parties[2]));
        }
        // DatePickerDialog compte les mois à partir de 0.
        new DatePickerDialog(this, (vue, annee, mois, jour) -> {
            dateLimite = String.format(Locale.US, "%04d-%02d-%02d", annee, mois + 1, jour);
            etDate.setText(String.format(Locale.US, "%02d/%02d/%04d", jour, mois + 1, annee));
        }, calendrier.get(Calendar.YEAR), calendrier.get(Calendar.MONTH),
                calendrier.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void enregistrer() {
        String titre = texte(etTache);
        String matiere = texte(etMatiere);
        String duree = texte(etDuree);
        List<String> points = Revision.notesEnPoints(texte(etDescription));

        if (titre.isEmpty() || matiere.isEmpty() || dateLimite == null
                || duree.isEmpty() || points.isEmpty()) {
            afficherErreur(R.string.erreur_champ_vide);
            return;
        }

        // Le champ n'accepte que 4 chiffres : la conversion ne peut pas échouer.
        int dureeMinutes = Integer.parseInt(duree);
        if (dureeMinutes == 0) {
            afficherErreur(R.string.erreur_duree);
            return;
        }

        new RevisionStore(this).ajouter(titre, matiere, dateLimite, dureeMinutes, points);
        finish();
    }

    private void afficherErreur(@StringRes int message) {
        tvErreur.setText(message);
        tvErreur.setTextColor(ContextCompat.getColor(this, R.color.erreur));
    }

    private static String texte(EditText champ) {
        return champ.getText().toString().trim();
    }
}