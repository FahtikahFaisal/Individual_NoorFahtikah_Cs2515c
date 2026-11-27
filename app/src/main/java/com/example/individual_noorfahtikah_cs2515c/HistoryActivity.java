package com.example.individual_noorfahtikah_cs2515c;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

/** Shows all saved estimates (Month + Final cost) in a ListView. */
public class HistoryActivity extends AppCompatActivity {

    public static final String EXTRA_BILL_ID = "bill_id";

    private ListView listBills;
    private TextView textEmpty, textCount;
    private DataHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DataHelper(this);
        listBills = findViewById(R.id.listBills);
        textEmpty = findViewById(R.id.textEmpty);
        textCount = findViewById(R.id.textCount);

        listBills.setEmptyView(textEmpty);

        // Click a record -> open detail page (view / edit / delete)
        listBills.setOnItemClickListener((parent, view, position, id) -> {
            BillRecord bill = (BillRecord) parent.getItemAtPosition(position);
            Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
            intent.putExtra(EXTRA_BILL_ID, bill.getId());
            startActivity(intent);
        });
    }

    // Reload every time we come back (after edit/delete)
    @Override
    protected void onResume() {
        super.onResume();
        List<BillRecord> bills = dbHelper.getAllBills();
        listBills.setAdapter(new BillAdapter(this, bills));
        textCount.setText(getResources().getQuantityString(R.plurals.record_count,
                bills.size(), bills.size()));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}