package com.example.unitconverter;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText inputValue;
    Spinner fromUnit, toUnit;
    TextView outputValue;
    Button convertBtn;

    String[] units;
    double[] factors = {
            1.0,        // Meter
            1000.0,     // Kilometer
            0.01,       // Centimeter
            0.001,      // Millimeter
            1609.34,    // Mile
            0.9144,     // Yard
            0.3048,     // Foot
            0.0254      // Inch
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputValue = findViewById(R.id.inputValue);
        fromUnit = findViewById(R.id.fromUnit);
        toUnit = findViewById(R.id.toUnit);
        outputValue = findViewById(R.id.outputValue);
        convertBtn = findViewById(R.id.convertBtn);

        units = getResources().getStringArray(R.array.length_units);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, units);
        fromUnit.setAdapter(adapter);
        toUnit.setAdapter(adapter);

        convertBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                convertUnits();
            }
        });
    }

    private void convertUnits() {
        String input = inputValue.getText().toString().trim();
        if (input.isEmpty()) {
            outputValue.setText("Please enter a value.");
            return;
        }

        int fromIndex = fromUnit.getSelectedItemPosition();
        int toIndex = toUnit.getSelectedItemPosition();

        double value = Double.parseDouble(input);
        double result = value * factors[fromIndex] / factors[toIndex];

        outputValue.setText(String.format("Result: %.4f %s", result, units[toIndex]));
    }
}
