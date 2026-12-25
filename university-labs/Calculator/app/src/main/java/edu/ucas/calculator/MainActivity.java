package edu.ucas.calculator;
import android.widget.*;
import android.os.Bundle;
import android.app.Activity;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        EditText a = findViewById(R.id.left), b = findViewById(R.id.right);
        TextView out = findViewById(R.id.result);
        for (int op : new int[]{R.id.add, R.id.subtract, R.id.multiply, R.id.divide}) {
            findViewById(op).setOnClickListener(v -> {
                try {
                    double x = Double.parseDouble(a.getText().toString());
                    double y = Double.parseDouble(b.getText().toString());
                    if (op == R.id.divide && y == 0) { out.setText("Cannot divide by zero"); return; }
                    out.setText(Double.toString(op == R.id.add ? x+y : op == R.id.subtract ? x-y :
                        op == R.id.multiply ? x*y : x/y));
                } catch (NumberFormatException e) { out.setText("Enter two numbers"); }
            });
        }
    }
}
