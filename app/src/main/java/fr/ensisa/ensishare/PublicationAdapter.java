package fr.ensisa.ensishare;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import fr.ensisa.ensishare.models.Publication;

public class PublicationAdapter
        extends RecyclerView.Adapter<PublicationAdapter.ViewHolder> {

    private final ArrayList<Publication> publications;

    private OnDeleteClickListener deleteListener;
    private boolean adminMode = false;

    public PublicationAdapter(ArrayList<Publication> publications) {
        this.publications = publications;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(
                        R.layout.item_publication,
                        parent,
                        false
                );

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position) {

        Publication publication = publications.get(position);

        holder.tvTitre.setText(
                publication.getTitre()
        );

        holder.tvDescription.setText(
                publication.getDescription()
        );

        holder.tvCategorie.setText(
                publication.getType()
        );

        holder.tvDate.setText(
                publication.getDatePublication()
        );

        if(adminMode){

            holder.btnDeletePublication
                    .setVisibility(View.VISIBLE);

            holder.btnDeletePublication
                    .setOnClickListener(v -> {

                        if(deleteListener != null){

                            deleteListener.onDeleteClick(
                                    publication
                            );
                        }
                    });

        }else{

            holder.btnDeletePublication
                    .setVisibility(View.GONE);
        }

        String categorie =
                publication.getType();

        if(categorie == null) return;

        switch (categorie.toLowerCase()) {

            case "tutorat":

                holder.colorBar.setBackgroundColor(
                        Color.parseColor("#7F77DD")
                );

                break;

            case "ressource":

                holder.colorBar.setBackgroundColor(
                        Color.parseColor("#378ADD")
                );

                break;

            case "stage":

                holder.colorBar.setBackgroundColor(
                        Color.parseColor("#1D9E75")
                );

                break;
        }
    }

    @Override
    public int getItemCount() {
        return publications.size();
    }

    public interface OnDeleteClickListener {
        void onDeleteClick(Publication publication);
    }

    public void setOnDeleteClickListener(
            OnDeleteClickListener listener) {

        this.deleteListener = listener;
    }

    public void setAdminMode(boolean adminMode) {
        this.adminMode = adminMode;
    }

    static class ViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvTitre;
        TextView tvDescription;
        TextView tvCategorie;
        TextView tvDate;
        View colorBar;
        ImageButton btnDeletePublication;

        public ViewHolder(@NonNull View itemView) {

            super(itemView);

            tvTitre =
                    itemView.findViewById(R.id.tvTitre);

            tvDescription =
                    itemView.findViewById(R.id.tvDescription);

            tvCategorie =
                    itemView.findViewById(R.id.tvCategorie);

            tvDate =
                    itemView.findViewById(R.id.tvDate);

            colorBar =
                    itemView.findViewById(R.id.colorBar);

            btnDeletePublication =
                    itemView.findViewById(
                            R.id.btnDeletePublication
                    );
        }
    }
}