package com.example.individual_noorfahtikah_cs2515c;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.slider.Slider;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Shows full detail of one record and lets the user edit or delete it. */
public class DetailActivity extends AppCompatActivity {

    private TextView textDetailMonth, textDetailUnits, textDetailTotal,
            textDetailRebate, textDetailFinal, textEditRebateValue;
    private Spinner spinnerEditMonth;
    private TextInputLayout layoutEditUnits;
    private TextInputEditText editEditUnits;
    private Slider sliderEditRebate;
    private Button buttonUpdate, buttonDelete;

    private DataHelper dbHelper;
    private BillRecord bill;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DataHelper(this);

        textDetailMonth = findViewById(R.id.textDetailMonth);
        textDetailUnits = findViewById(R.id.textDetailUnits);
        textDetailTotal = findViewById(R.id.textDetailTotal);
        textDetailRebate = findViewById(R.id.textDetailRebate);
        textDetailFinal = findViewById(R.id.textDetailFinal);
        spinnerEditMonth = findViewById(R.id.spinnerEditMonth);
        layoutEditUnits = findViewById(R.id.layoutEditUnits);
        editEditUnits = findViewById(R.id.editEditUnits);
        sliderEditRebate = findViewById(R.id.sliderEditRebate);
        textEditRebateValue = findViewById(R.id.textEditRebateValue);
        buttonUpdate = findViewById(R.id.buttonUpdate);
        buttonDelete = findViewById(R.id.buttonDelete);

        // Get the record id sent from HistoryActivity
        long id = getIntent().getLongExtra(HistoryActivity.EXTRA_BILL_ID, -1);
        bill = dbHelper.getBill(id);
        if (bill == null) {
            Toast.makeText(this, R.string.msg_record_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ArrayAdapter<CharSequence> monthAdapter = ArrayAdapter.createFromResource(
                this, R.array.months, android.R.layout.simple_spinner_item);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEditMonth.setAdapter(monthAdapter);

        sliderEditRebate.setLabelFormatter(value -> (int) value + "%");
        sliderEditRebate.addOnChangeListener((slider, value, fromUser) ->
                textEditRebateValue.setText(getString(R.string.rebate_value, (int) value)));

        editEditUnits.setOnFocusChangeListener((v, hasFocus) -> layoutEditUnits.setError(null));

        showDetail();
        fillEditForm();

        buttonUpdate.setOnClickListener(v -> updateRecord());
        buttonDelete.setOnClickListener(v -> confirmDelete());
    }

    private void showDetail() {
        textDetailMonth.setText(bill.getMonth());
        textDetailUnits.setText(getString(R.string.units_value, bill.getUnits()));
        textDetailTotal.setText(BillCalculator.formatRM(bill.getTotalCharges()));
        textDetailRebate.setText(getString(R.string.rebate_value, bill.getRebate()));
        textDetailFinal.setText(BillCalculator.formatRM(bill.getFinalCost()));
    }

    private void fillEditForm() {
        spinnerEditMonth.setSelection(bill.getMonthIndex());
        editEditUnits.setText(String.valueOf(bill.getUnits()));
        sliderEditRebate.setValue(bill.getRebate());
        textEditRebateValue.setText(getString(R.string.rebate_value, bill.getRebate()));
    }

    private void updateRecord() {
        hideKeyboard();
        int monthPos = spinnerEditMonth.getSelectedItemPosition();
        if (monthPos == 0) {
            Toast.makeText(this, R.string.error_month, Toast.LENGTH_SHORT).show();
            return;
        }
        String unitsText = editEditUnits.getText() == null ? "" : editEditUnits.getText().toString().trim();
        String error = BillCalculator.validateUnits(unitsText);
        layoutEditUnits.setError(error);
        if (error != null) {
            Toast.makeText(this, R.string.msg_fix_errors, Toast.LENGTH_SHORT).show();
            return;
        }

        int units = Integer.parseInt(unitsText);
        int rebate = (int) sliderEditRebate.getValue();
        double total = BillCalculator.calculateTotalCharges(units);
        double finalCost = BillCalculator.calculateFinalCost(total, rebate);

        bill.setMonthIndex(monthPos);
        bill.setMonth(spinnerEditMonth.getSelectedItem().toString());
        bill.setUnits(units);
        bill.setRebate(rebate);
        bill.setTotalCharges(total);
        bill.setFinalCost(finalCost);

        if (dbHelper.updateBill(bill) > 0) {
            showDetail();
            Toast.makeText(this, R.string.msg_updated, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, R.string.msg_update_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, bill.getMonth(),
                        BillCalculator.formatRM(bill.getFinalCost())))
                .setIcon(R.drawable.ic_delete)
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    dbHelper.deleteBill(bill.getId());
                    Toast.makeText(this, R.string.msg_deleted, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void hideKeyboard() {
        View view = getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}