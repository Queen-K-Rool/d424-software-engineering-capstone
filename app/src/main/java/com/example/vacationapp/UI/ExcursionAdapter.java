package com.example.vacationapp.UI;// package com.example.vacationapp.UI;  // <-- keep your existing package line

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vacationapp.R;
import com.example.vacationapp.entities.Excursion;
import com.example.vacationapp.UI.ExcursionDetails;

import java.util.ArrayList;
import java.util.List;

public class ExcursionAdapter extends RecyclerView.Adapter<ExcursionAdapter.ExcursionViewHolder> {

    private final LayoutInflater mInflater;
    private final Context context;
    private List<Excursion> mExcursions = new ArrayList<>();

    public ExcursionAdapter(Context context) {
        this.context = context;
        this.mInflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public ExcursionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = mInflater.inflate(R.layout.excursion_list_item, parent, false);
        return new ExcursionViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ExcursionViewHolder holder, int position) {
        if (mExcursions == null || mExcursions.isEmpty()) return;

        final Excursion current = mExcursions.get(position);
        holder.nameView.setText(current.getExcursionName());


         holder.detailView.setText(current.getExcursionDate());
        holder.noteView.setText(current.getNote());

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ExcursionDetails.class);
            intent.putExtra("excursionID", current.getExcursionID());
            intent.putExtra("vacationID", current.getVacationID());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return (mExcursions == null) ? 0 : mExcursions.size();
    }

    public void setmExcursions(List<Excursion> excursions) {
        this.mExcursions = excursions != null ? excursions : new ArrayList<>();
        notifyDataSetChanged();
    }

    static class ExcursionViewHolder extends RecyclerView.ViewHolder {
        final TextView nameView;
        final TextView detailView;
        final TextView noteView;
        ExcursionViewHolder(@NonNull View itemView) {
            super(itemView);
            nameView = itemView.findViewById(R.id.textView3);
            detailView = itemView.findViewById(R.id.textView4);
            noteView = itemView.findViewById(R.id.textView5);

        }
    }
}
