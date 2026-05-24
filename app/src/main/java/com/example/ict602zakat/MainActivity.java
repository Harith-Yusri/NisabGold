package com.example.ict602zakat;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText inputWeight, inputPrice;
    private RadioButton radioKeep;
    private TextView tvTotalValue, tvPayableValue, tvTotalZakat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize UI components
        inputWeight = findViewById(R.id.inputValueGoldWeight);
        inputPrice = findViewById(R.id.inputValuePerGram);
        radioKeep = findViewById(R.id.radioKeep);
        tvTotalValue = findViewById(R.id.tvTotalValue);
        tvPayableValue = findViewById(R.id.tvPayableValue);
        tvTotalZakat = findViewById(R.id.tvTotalZakat);
        Button btnCalculate = findViewById(R.id.btnCalculate);
        Button btnClear = findViewById(R.id.btnClear);

        btnCalculate.setOnClickListener(v -> calculateZakat());
        btnClear.setOnClickListener(v -> clearFields());
    }

    private void clearFields() {
        inputWeight.setText("");
        inputPrice.setText("");
        tvTotalValue.setText(getString(R.string.rm_0_00));
        tvPayableValue.setText(getString(R.string.rm_0_00));
        tvTotalZakat.setText(getString(R.string.rm_0_00));
        inputWeight.requestFocus();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_about) {
            Intent intent = new Intent(this, AboutActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_share) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "NisabGold App");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Check out the NisabGold App: https://github.com/Harith-Yusri/NisabGold");
            startActivity(Intent.createChooser(shareIntent, "Share via"));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @SuppressLint("SetTextI18n")
    private void calculateZakat() {
        String weightStr = inputWeight.getText().toString().trim();
        String priceStr = inputPrice.getText().toString().trim();

        if (weightStr.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Please enter all values", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double weight = Double.parseDouble(weightStr);
            double price = Double.parseDouble(priceStr);
            
            double totalValue = weight * price;
            double payableValue = 0;

            if (radioKeep.isChecked()) {
                // Subtract 85g as per the instruction's "Uruf threshold" notice
                if (weight > 85) {
                    payableValue = (weight - 85) * price;
                }
            } else {
                // Subtract 200g as per the instruction's "Uruf threshold" notice
                if (weight > 200) {
                    payableValue = (weight - 200) * price;
                }
            }

            double zakatDue = payableValue * 0.025;

            tvTotalValue.setText(String.format(Locale.getDefault(), "RM %.2f", totalValue));
            tvPayableValue.setText(String.format(Locale.getDefault(), "RM %.2f", payableValue));
            tvTotalZakat.setText(String.format(Locale.getDefault(), "RM %.2f", zakatDue));

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input format", Toast.LENGTH_SHORT).show();
        }
    }
}
