package com.example.vacationapp.UI;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vacationapp.report.ReportRow;
import com.example.vacationapp.databinding.ItemReportRowBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.VH> {
    private final List<ReportRow> items = new ArrayList<>();
    public void submit(List<ReportRow> list) { items.clear(); items.addAll(list); notifyDataSetChanged(); }

    static class VH extends RecyclerView.ViewHolder {
        final ItemReportRowBinding vb;
        VH(ItemReportRowBinding b) { super(b.getRoot()); vb = b; }
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemReportRowBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        ReportRow r = items.get(pos);
        h.vb.colTitle.setText(r.getTitle());
        h.vb.colDates.setText(r.getDates());
        h.vb.colLodging.setText(r.getLodging());
        h.vb.colExcursions.setText(r.getExcursions());
        h.vb.colUpdated.setText(new SimpleDateFormat("MM-dd-yyyy HH:mm", Locale.US).format(new Date(r.getLastUpdated())));
    }

    @Override public int getItemCount() { return items.size(); }
}