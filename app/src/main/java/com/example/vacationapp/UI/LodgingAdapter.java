package com.example.vacationapp.UI;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vacationapp.R;
import com.example.vacationapp.entities.Lodging;

import java.util.ArrayList;
import java.util.List;

public class LodgingAdapter extends RecyclerView.Adapter<LodgingAdapter.VH> {
    public interface RowClick {
        void onClick(Lodging l);
    }

    private final LayoutInflater inf;
    private List<Lodging> items = new ArrayList<>();
    private final RowClick rowClick;

    public LodgingAdapter(Context c, RowClick rc) {
        inf = LayoutInflater.from(c);
        rowClick = rc;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, sub;

        VH(View v) {
            super(v);
            title = v.findViewById(R.id.title);
            sub = v.findViewById(R.id.sub);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int vt) {
        return new VH(inf.inflate(R.layout.item_lodging_row, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Lodging l = items.get(pos);
        h.title.setText(l.hotelName);
        h.sub.setText(l.nights + " nights @ " + l.nightlyRate);
        h.itemView.setOnClickListener(v -> rowClick.onClick(l));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void submit(List<Lodging> list) {
        items = list == null ? new ArrayList<>() : list;
        notifyDataSetChanged();
    }
}
