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
import com.example.d308project.entities.Vacation;
import java.util.ArrayList;
import java.util.List;

//Separate Adapters from UI facilitate scalability
public class VacationAdapter extends RecyclerView.Adapter<VacationAdapter.VacationViewHolder> {

    private List<Vacation> Vacations = new ArrayList<>();
    private final Context context;

    public VacationAdapter(Context context) {
        this.context = context;
    }

    public class VacationViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private final TextView vacationTitleText;
        private final TextView vacationDateText;

        public VacationViewHolder(@NonNull View itemView) {
            super(itemView);
            vacationTitleText = itemView.findViewById(R.id.excursionTitleText);
            vacationDateText = itemView.findViewById(R.id.excursionDateText);
            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View view) {
            int position = getAdapterPosition();
            if (position != RecyclerView.NO_POSITION) {
                Vacation current = Vacations.get(position);
                Intent intent = new Intent(context, VacationDetails.class);
                intent.putExtra("id", current.getVacationId());
                intent.putExtra("title", current.getVacationTitle());
                intent.putExtra("hotel", current.getVacationHotel());
                intent.putExtra("startdate", current.getStartDate());
                intent.putExtra("enddate", current.getEndDate());
                context.startActivity(intent);
            }
        }
    }

    @NonNull
    @Override
    public VacationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(context).inflate(R.layout.vacation_list_item, parent, false);
        return new VacationViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull VacationViewHolder holder, int position) {
        Vacation current = Vacations.get(position);
        holder.vacationTitleText.setText(current.getVacationTitle());
        holder.vacationDateText.setText(current.getStartDate() + " - " + current.getEndDate());
    }

    @Override
    public int getItemCount() {
        return Vacations.size();
    }

    public void setVacations(List<Vacation> vacations) {
        Vacations = new ArrayList<>(vacations);
        notifyDataSetChanged();
    }
}
