package com.wVChat_9255903;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;

import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText editTextNumber, editTextCurrencyCode;
    private AppCompatButton btnFormat, btnCopy, btnShare, btnReset;
    private CardView resultCardMoneyFormX;
    private TextView textFormattedCurrency;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextNumber = findViewById(R.id.editTextNumber);
        editTextCurrencyCode = findViewById(R.id.editTextCurrencyCode);
        btnFormat = findViewById(R.id.btnFormat);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCardMoneyFormX = findViewById(R.id.resultCardMoneyFormX);
        textFormattedCurrency = findViewById(R.id.textFormattedCurrency);

        // Make result card visible by default with placeholder text
        resultCardMoneyFormX.setVisibility(View.VISIBLE);
        textFormattedCurrency.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnFormat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                formatCurrency();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                resetFields();
            }
        });
    }

    private void formatCurrency() {
        String numStr = editTextNumber.getText().toString().trim();
        String codeStr = editTextCurrencyCode.getText().toString().trim().toUpperCase();

        if (numStr.isEmpty() || codeStr.isEmpty()) {
            Toast.makeText(this, "Please enter a number and currency code.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double value = Double.parseDouble(numStr);

            // Create a currency-aware formatter for the device locale
            NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.getDefault());
            try {
                Currency currency = Currency.getInstance(codeStr);
                nf.setCurrency(currency);
            } catch (IllegalArgumentException iae) {
                // Invalid currency code: warn and continue with default locale currency
                Toast.makeText(this, "Unknown currency code; using default locale currency.", Toast.LENGTH_SHORT).show();
            }

            resultText = nf.format(value);
            textFormattedCurrency.setText(resultText);

            // Show copy/share buttons after a successful format
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);

            // Clear inputs for convenience
            editTextNumber.setText("");
            editTextCurrencyCode.setText("");
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter a valid number.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText == null || resultText.isEmpty()) {
            Toast.makeText(this, "Nothing to copy.", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("MoneyFormX Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText == null || resultText.isEmpty()) {
            Toast.makeText(this, "Nothing to share.", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share formatted currency"));
    }

    private void resetFields() {
        // Keep the result card visible but restore the default placeholder message
        resultText = "";
        textFormattedCurrency.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
        editTextNumber.setText("");
        editTextCurrencyCode.setText("");
        Toast.makeText(this, "Reset to default view.", Toast.LENGTH_SHORT).show();
    }
}