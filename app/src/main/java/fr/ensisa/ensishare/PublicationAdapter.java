package fr.ensisa.ensishare;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import fr.ensisa.ensishare.models.Publication;

public class PublicationAdapter
        extends RecyclerView.Adapter<PublicationAdapter.PublicationViewHolder> {

    private final ArrayList<Publication> publications;

    public PublicationAdapter(ArrayList<Publication> publications) {
        this.publications = publications;
    }

    @NonNull
    @Override
    public PublicationViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(
                        R.layout.item_publication,
                        parent,
                        false
                );

        return new PublicationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull PublicationViewHolder holder,
            int position) {

        Publication publication = publications.get(position);

        holder.tvTitre.setText(
                publication.getTitre()
        );

        holder.tvDescription.setText(
                publication.getDescription()
        );

        holder.tvType.setText(
                "Type : " + publication.getType()
        );
    }

    @Override
    public int getItemCount() {
        return publications.size();
    }

    static class PublicationViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvTitre;
        TextView tvDescription;
        TextView tvType;

        public PublicationViewHolder(@NonNull View itemView) {
            super(itemView);

            tvTitre = itemView.findViewById(R.id.tvTitre);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvType = itemView.findViewById(R.id.tvType);
        }
    }
}