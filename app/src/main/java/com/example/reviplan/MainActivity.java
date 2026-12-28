package com.example.reviplan;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RevisionStore store;
    private RevisionAdapter adapter;
    private TextView tvMatiereFavorite;
    private TextView tvNombre;
    private RecyclerView rvRevisions;
    private View tvListeVide;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        store = new RevisionStore(this);
        tvMatiereFavorite = findViewById(R.id.tvMatiereFavorite);
        tvNombre = findViewById(R.id.tvNombre);
        tvListeVide = findViewById(R.id.tvListeVide);

        adapter = new RevisionAdapter(this::ouvrirDetail);
        rvRevisions = findViewById(R.id.rvRevisions);
        rvRevisions.setAdapter(adapter);

        findViewById(R.id.btnAjouter).setOnClickListener(
                v -> startActivity(new Intent(this, NewRevision.class)));
    }

    /** Appelé aussi au retour des autres écrans : la liste et la favorite restent à jour. */
    @Override
    protected void onResume() {
        super.onResume();
        List<Revision> revisions = store.getRevisions();
        adapter.setRevisions(revisions);
        tvNombre.setText(String.valueOf(revisions.size()));
        rvRevisions.setVisibility(revisions.isEmpty() ? View.GONE : View.VISIBLE);
        tvListeVide.setVisibility(revisions.isEmpty() ? View.VISIBLE : View.GONE);
        tvMatiereFavorite.setText(store.getMatiereFavorite());
    }

    private void ouvrirDetail(Revision revision) {
        Intent intent = new Intent(this, DetailPage.class);
        intent.putExtra(DetailPage.EXTRA_REVISION_ID, revision.getId());
        startActivity(intent);
    }
}