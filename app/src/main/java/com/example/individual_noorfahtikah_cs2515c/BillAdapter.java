package com.example.individual_noorfahtikah_cs2515c;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.List;

/** ListView adapter - shows Month and Final cost only. */
public class BillAdapter extends ArrayAdapter<BillRecord> {

    public BillAdapter(@NonNull Context context, @NonNull List<BillRecord> bills) {
        super(context, 0, bills);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_bill, parent, false);
        }
        BillRecord bill = getItem(position);
        TextView tvMonth = convertView.findViewById(R.id.textItemMonth);
        TextView tvFinal = convertView.findViewById(R.id.textItemFinal);

        if (bill != null) {
            tvMonth.setText(bill.getMonth());
            tvFinal.setText(BillCalculator.formatRM(bill.getFinalCost()));
        }
        return convertView;
    }
}