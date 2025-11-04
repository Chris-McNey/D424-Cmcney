package com.example.d308project.UI;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.d308project.R;
import com.example.d308project.entities.Excursion;
import java.util.ArrayList;
import java.util.List;

//Separate Adapters from UI facilitate scalability
public class ExcursionAdapter extends RecyclerView.Adapter<ExcursionAdapter.ExcursionViewHolder> {

    private List<Excursion> Excursions = new ArrayList<>();
    private final Context context;

    public ExcursionAdapter(Context context) {
        this.context = context;
    }

    public class ExcursionViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private final TextView excursionTitleText;
        private final TextView excursionDateText;

        public ExcursionViewHolder(@NonNull View itemView) {
            super(itemView);
            excursionTitleText = itemView.findViewById(R.id.excursionTitleText);
            excursionDateText = itemView.findViewById(R.id.excursionDateText);
            itemView.setOnClickListener(this);
        }
// example of polymorphism
        @Override
        public void onClick(View view) {
            int position = getAdapterPosition();
            if (position != RecyclerView.NO_POSITION) {
                Excursion current = Excursions.get(position);
                Intent intent = new Intent(context, ExcursionDetails.class);
                intent.putExtra("id", current.getExcursionID());
                intent.putExtra("title", current.getExcursionTitle());
                intent.putExtra("vacationID", current.getVacationID());
                intent.putExtra("date", current.getExcursionDate());
                context.startActivity(intent);
            }
        }
    }

    @NonNull
    @Override
    public ExcursionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(context).inflate(R.layout.excursion_list_item, parent, false);
        return new ExcursionViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ExcursionViewHolder holder, int position) {
        Excursion current = Excursions.get(position);
        holder.excursionTitleText.setText(current.getExcursionTitle());
        holder.excursionDateText.setText(current.getExcursionDate());
    }

    @Override
    public int getItemCount() {
        return Excursions.size();
    }

    public void setExcursions(List<Excursion> excursions) {
        Excursions = new ArrayList<>(excursions);
        notifyDataSetChanged();
    }
}
