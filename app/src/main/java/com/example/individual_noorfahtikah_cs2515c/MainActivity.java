package com.example.individual_noorfahtikah_cs2515c;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.slider.Slider;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class MainActivity extends AppCompatActivity {

    // 1. Declare class-level View objects
    private Spinner spinnerMonth;
    private TextView textMonthError, textRebateValue;
    private TextInputLayout layoutUnits;
    private TextInputEditText editUnits;
    private Slider sliderRebate;
    private Button buttonCalculate, buttonClear, buttonSave, buttonHistory;
    private MaterialCardView cardResult;
    private TextView textResultMonth, textTotalCharges, textRebateAmount, textFinalCost, textBreakdown;

    private DataHelper dbHelper;

    // last calculated result (saved when user taps SAVE)
    private boolean hasResult = false;
    private String lastMonth;
    private int lastMonthIndex, lastUnits, lastRebate;
    private double lastTotal, lastFinal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DataHelper(this);

        // 2. Assign View objects using findViewById
        spinnerMonth = findViewById(R.id.spinnerMonth);
        textMonthError = findViewById(R.id.textMonthError);
        layoutUnits = findViewById(R.id.layoutUnits);
        editUnits = findViewById(R.id.editUnits);
        sliderRebate = findViewById(R.id.sliderRebate);
        textRebateValue = findViewById(R.id.textRebateValue);
        buttonCalculate = findViewById(R.id.buttonCalculate);
        buttonClear = findViewById(R.id.buttonClear);
        buttonSave = findViewById(R.id.buttonSave);
        buttonHistory = findViewById(R.id.buttonHistory);
        cardResult = findViewById(R.id.cardResult);
        textResultMonth = findViewById(R.id.textResultMonth);
        textTotalCharges = findViewById(R.id.textTotalCharges);
        textRebateAmount = findViewById(R.id.textRebateAmount);
        textFinalCost = findViewById(R.id.textFinalCost);
        textBreakdown = findViewById(R.id.textBreakdown);

        // Month spinner (index 0 = "Select month")
        ArrayAdapter<CharSequence> monthAdapter = ArrayAdapter.createFromResource(
                this, R.array.months, android.R.layout.simple_spinner_item);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);

        // Rebate slider (0% - 5%)
        sliderRebate.setLabelFormatter(value -> (int) value + "%");
        updateRebateLabel((int) sliderRebate.getValue());

        // 3. Use the View objects
        setupInputListeners();

        buttonCalculate.setOnClickListener(v -> calculate());
        buttonClear.setOnClickListener(v -> clearForm());
        buttonSave.setOnClickListener(v -> saveResult());
        buttonHistory.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, HistoryActivity.class)));
    }

    private void setupInputListeners() {
        spinnerMonth.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) textMonthError.setVisibility(View.GONE);
                invalidateResult();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        editUnits.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                layoutUnits.setError(null);
                invalidateResult();
            }
        });

        sliderRebate.addOnChangeListener((slider, value, fromUser) -> {
            updateRebateLabel((int) value);
            invalidateResult();
        });
    }

    private void updateRebateLabel(int rebate) {
        textRebateValue.setText(getString(R.string.rebate_value, rebate));
    }

    /** If the user changes any input after calculating, they must calculate again before saving. */
    private void invalidateResult() {
        if (hasResult) {
            hasResult = false;
            cardResult.setVisibility(View.GONE);
            buttonSave.setEnabled(false);
        }
    }

    private void calculate() {
        hideKeyboard();
        boolean valid = true;

        // Validate month
        int monthPos = spinnerMonth.getSelectedItemPosition();
        if (monthPos == 0) {
            textMonthError.setVisibility(View.VISIBLE);
            valid = false;
        } else {
            textMonthError.setVisibility(View.GONE);
        }

        // Validate units
        String unitsText = editUnits.getText() == null ? "" : editUnits.getText().toString().trim();
        String error = BillCalculator.validateUnits(unitsText);
        layoutUnits.setError(error);
        if (error != null) valid = false;

        if (!valid) {
            Snackbar.make(findViewById(R.id.rootMain), R.string.msg_fix_errors, Snackbar.LENGTH_SHORT).show();
            return;
        }

        // Calculate
        lastMonthIndex = monthPos;
        lastMonth = spinnerMonth.getSelectedItem().toString();
        lastUnits = Integer.parseInt(unitsText);
        lastRebate = (int) sliderRebate.getValue();
        lastTotal = BillCalculator.calculateTotalCharges(lastUnits);
        lastFinal = BillCalculator.calculateFinalCost(lastTotal, lastRebate);
        double rebateAmount = BillCalculator.calculateRebateAmount(lastTotal, lastRebate);

        // Display result on the same page
        textResultMonth.setText(getString(R.string.result_heading, lastMonth, lastUnits));
        textTotalCharges.setText(BillCalculator.formatRM(lastTotal));
        textRebateAmount.setText(getString(R.string.rebate_amount, lastRebate,
                BillCalculator.formatRM(rebateAmount)));
        textFinalCost.setText(BillCalculator.formatRM(lastFinal));
        textBreakdown.setText(BillCalculator.getBreakdown(lastUnits));

        cardResult.setVisibility(View.VISIBLE);
        buttonSave.setEnabled(true);
        buttonSave.setText(R.string.btn_save);
        hasResult = true;
    }

    private void saveResult() {
        if (!hasResult) {
            Toast.makeText(this, R.string.msg_calculate_first, Toast.LENGTH_SHORT).show();
            return;
        }
        BillRecord record = new BillRecord(0, lastMonth, lastMonthIndex, lastUnits,
                lastRebate, lastTotal, lastFinal);
        long id = dbHelper.insertBill(record);

        if (id == -1) {
            Toast.makeText(this, R.string.msg_save_failed, Toast.LENGTH_LONG).show();
            return;
        }
        buttonSave.setEnabled(false);
        buttonSave.setText(R.string.btn_saved);

        Snackbar.make(findViewById(R.id.rootMain),
                        getString(R.string.msg_saved, lastMonth), Snackbar.LENGTH_LONG)
                .setAction(R.string.action_view, v ->
                        startActivity(new Intent(MainActivity.this, HistoryActivity.class)))
                .show();
    }

    private void clearForm() {
        spinnerMonth.setSelection(0);
        editUnits.setText("");
        layoutUnits.setError(null);
        sliderRebate.setValue(0);
        textMonthError.setVisibility(View.GONE);
        hasResult = true;   // force invalidate to hide the card
        invalidateResult();
        editUnits.clearFocus();
        Toast.makeText(this, R.string.msg_cleared, Toast.LENGTH_SHORT).show();
    }

    private void hideKeyboard() {
        View view = getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    // Title bar menu: History & About
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_history) {
            startActivity(new Intent(this, HistoryActivity.class));
            return true;
        } else if (id == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}