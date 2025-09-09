package com.example.vacationapp.UI;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vacationapp.R;
import com.example.vacationapp.entities.Transport;

import java.util.ArrayList;
import java.util.List;

public class TransportAdapter extends RecyclerView.Adapter<TransportAdapter.VH> {

    public interface RowClick {
        void onClick(Transport t);
    }

    private final LayoutInflater inflater;
    private final RowClick rowClick;
    private List<Transport> items = new ArrayList<>();

    public TransportAdapter(Context ctx, RowClick rowClick) {
        this.inflater = LayoutInflater.from(ctx);
        this.rowClick = rowClick;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, sub;

        VH(@NonNull View v) {
            super(v);
            title = v.findViewById(R.id.title);
            sub = v.findViewById(R.id.sub);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = inflater.inflate(R.layout.item_transport_row, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Transport t = items.get(pos);
        h.title.setText(t.mode + " - " + t.carrier);
        h.sub.setText("Depart: " + t.departDate + "   Return: " + t.returnDate);
        h.itemView.setOnClickListener(v -> rowClick.onClick(t));
    }

    @Override
    public int getItemCount() {
        return items == null ? 0 : items.size();
    }

    public void submit(List<Transport> list) {
        items = list == null ? new ArrayList<>() : list;
        notifyDataSetChanged();
    }
}
