package com.finpla.ui;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.finpla.R;
import com.finpla.model.TransactionDto;
import com.finpla.utils.Constants;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class TxnAdapter extends RecyclerView.Adapter<TxnAdapter.VH> {
    private final List<TransactionDto> items;
    
    public TxnAdapter(List<TransactionDto> items) { 
        this.items = items;
    }
    
    public void updateData(List<TransactionDto> newItems) {
        items.clear();
        items.addAll(newItems);
        // Sort by date descending (newest first)
        Collections.sort(items, (t1, t2) -> {
            if (t1.date == null || t2.date == null) return 0;
            return t2.date.compareTo(t1.date);
        });
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_txn, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        TransactionDto t = items.get(position);
        h.line1.setText(t.category + " • " + t.type + " • " + t.date);
        
        String amountText;
        if (Constants.TYPE_INCOME.equals(t.type)) {
            amountText = "+₹" + String.format("%.2f", Math.abs(t.amount));
            h.line2.setTextColor(Color.parseColor("#4CAF50")); // Green for income
        } else {
            amountText = "-₹" + String.format("%.2f", Math.abs(t.amount));
            h.line2.setTextColor(Color.parseColor("#F44336")); // Red for expense
        }
        
        if (t.notes != null && !t.notes.isEmpty()) {
            amountText += " • " + t.notes;
        }
        h.line2.setText(amountText);
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView line1, line2;
        VH(@NonNull View itemView) {
            super(itemView);
            line1 = itemView.findViewById(R.id.tvLine1);
            line2 = itemView.findViewById(R.id.tvLine2);
        }
    }
}
