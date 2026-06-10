package fr.ensisa.ensishare;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import fr.ensisa.ensishare.models.Publication;
import android.graphics.Color;

public class PublicationProfileAdapter
        extends RecyclerView.Adapter<PublicationProfileAdapter.ViewHolder> {

    private final ArrayList<Publication> publications;

    public PublicationProfileAdapter(ArrayList<Publication> publications) {
        this.publications = publications;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(
                        R.layout.item_profil,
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
        holder.tvmail.setText(
                "Mail : "+publication.getAuteurId()
        );

        holder.tvDate.setText(
                publication.getDatePublication()
        );

        holder.btnDeletePublication.setOnClickListener(v -> {

            if(deleteListener != null){
                deleteListener.onDeleteClick(
                        publications.get(position)
                );
            }
        });

        String categorie =
                publication.getType();
        ArrayList<String> fillyear=new ArrayList<String>();
        String f;
        if(publication.getAnnee().toString().contains(";")){
            String[] years;
            years=publication.getAnnee().toString().split(";");
            for(String i:years){
                if( i!=null) {
                    if (!i.equals("none") && !fillyear.contains(i) && !i.equals("Aucun")) {
                        fillyear.add(i);
                    }
                }
            }
        }else{

            if(publication.getAnnee()!=null ) {
                f=publication.getAnnee().toString();
                if (!f.equals("none") && !fillyear.contains(f) && !f.equals("Aucun")) {
                    fillyear.add(f);
                }
            }
        }
        if(publication.getFiliere().toString().contains(";")){
            String[] filieres=publication.getFiliere().split(";");
            for(String i:filieres){
                if( i!=null) {
                    if (!i.equals("none") && !fillyear.contains(i) && !i.equals("Aucun")) {
                        fillyear.add(i);
                    }
                }
            }
        }else{

            if(publication.getFiliere()!=null ) {
                f=publication.getFiliere().toString();
                if (!f.equals("none") && !fillyear.contains(f) && !f.equals("Aucun")) {
                    fillyear.add(f);
                }
            }
        }


        if(!fillyear.isEmpty()) {
            holder.tvFillYear.setText(
                    fillyear.toString()
            );
        }else{
            holder.tvFillYear.setText(
                    "ET MERDE!!!"
            );
        }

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

    static class ViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvTitre;
        TextView tvDescription;
        TextView tvCategorie;

        TextView tvDate;
        View colorBar;
        ImageButton btnDeletePublication;
        TextView tvFillYear;
        TextView tvmail;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvTitre =
                    itemView.findViewById(R.id.tvTitre);
            tvmail =
                    itemView.findViewById(R.id.tvmail);

            tvDescription =
                    itemView.findViewById(R.id.tvDescription);

            tvCategorie =
                    itemView.findViewById(R.id.tvCategorie);

            tvDate =
                    itemView.findViewById(R.id.tvDate);

            colorBar =
                    itemView.findViewById(R.id.colorBar);

            btnDeletePublication =
                    itemView.findViewById(R.id.btnDeletePublication);
            tvFillYear=
                    itemView.findViewById(R.id.tvFillYear);
        }
    }
    public interface OnDeleteClickListener {
        void onDeleteClick(Publication publication);
    }
    private OnDeleteClickListener deleteListener;

    public void setOnDeleteClickListener(
            OnDeleteClickListener listener) {

        this.deleteListener = listener;
    }
}