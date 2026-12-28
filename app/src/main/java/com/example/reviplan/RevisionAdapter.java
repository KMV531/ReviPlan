package com.example.reviplan;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/** Affiche chaque révision sous forme de carte dans la liste de l'écran principal. */
public class RevisionAdapter extends RecyclerView.Adapter<RevisionAdapter.CarteViewHolder> {

    public interface OnRevisionClickListener {
        void onRevisionClick(Revision revision);
    }

    private final OnRevisionClickListener listener;
    private List<Revision> revisions = new ArrayList<>();

    public RevisionAdapter(OnRevisionClickListener listener) {
        this.listener = listener;
    }

    // La liste est courte : la redessiner en entier suffit.
    @SuppressLint("NotifyDataSetChanged")
    public void setRevisions(List<Revision> revisions) {
        this.revisions = revisions;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CarteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vue = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_revision, parent, false);
        return new CarteViewHolder(vue);
    }

    @Override
    public void onBindViewHolder(@NonNull CarteViewHolder holder, int position) {
        Revision revision = revisions.get(position);
        holder.titre.setText(revision.getTitre());
        holder.matiere.setText(revision.getMatiere());
        holder.duree.setText(holder.itemView.getContext()
                .getString(R.string.format_duree, revision.getDureeMinutes()));
        holder.date.setText(revision.getDateCourte());
        holder.itemView.setOnClickListener(v -> listener.onRevisionClick(revision));
    }

    @Override
    public int getItemCount() {
        return revisions.size();
    }

    static class CarteViewHolder extends RecyclerView.ViewHolder {
        final TextView titre;
        final TextView matiere;
        final TextView duree;
        final TextView date;

        CarteViewHolder(@NonNull View vue) {
            super(vue);
            titre = vue.findViewById(R.id.tvTitre);
            matiere = vue.findViewById(R.id.tvMatiere);
            duree = vue.findViewById(R.id.tvDuree);
            date = vue.findViewById(R.id.tvDate);
        }
    }
}
