package com.example.currencyrates;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private final List<CurrencyRate> allRates = new ArrayList<>();
    private final DataLoader dataLoader = new DataLoader();

    private ArrayAdapter<CurrencyRate> ratesAdapter;
    private EditText txtFilter;
    private TextView txtStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtFilter = findViewById(R.id.txtFilter);
        txtStatus = findViewById(R.id.txtStatus);
        ListView lstRates = findViewById(R.id.lstRates);
        ratesAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1);
        lstRates.setAdapter(ratesAdapter);

        txtFilter.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
                showRates();
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });

        loadRates();
        findViewById(R.id.btnRefresh).setOnClickListener(view -> loadRates());
    }

    @Override
    protected void onDestroy() {
        dataLoader.shutdown();
        super.onDestroy();
    }

    private void loadRates() {
        txtStatus.setText(R.string.loading);
        dataLoader.load(new DataLoader.Callback() {
            @Override
            public void onLoaded(List<CurrencyRate> rates) {
                allRates.clear();
                allRates.addAll(rates);
                showRates();
            }

            @Override
            public void onError() {
                txtStatus.setText(R.string.load_error);
            }
        });
    }

    private void showRates() {
        String query = txtFilter.getText().toString().trim();
        ratesAdapter.clear();
        for (CurrencyRate rate : allRates) {
            if (rate.matches(query)) {
                ratesAdapter.add(rate);
            }
        }
        if (!allRates.isEmpty()) {
            txtStatus.setText(ratesAdapter.isEmpty() ? R.string.no_match : R.string.base_currency);
        }
    }
}
