package br.edu.utfpr.duende;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ConfigPinActivity extends AppCompatActivity {

    private EditText edtNovoPin, edtConfirmarPin;
    private Button btnSalvarPin;
    private PreferenciasManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_config_pin);

        prefs = new PreferenciasManager(this);

        edtNovoPin = findViewById(R.id.edtNovoPin);
        edtConfirmarPin = findViewById(R.id.edtConfirmarPin);
        btnSalvarPin = findViewById(R.id.btnSalvarPin);

        btnSalvarPin.setOnClickListener(v -> {
            String novoPin = edtNovoPin.getText().toString().trim();
            String confirmacao = edtConfirmarPin.getText().toString().trim();

            if (!novoPin.matches("\\d{4}")) {
                edtNovoPin.setError("Digite exatamente 4 números");
                return;
            }
            if (!novoPin.equals(confirmacao)) {
                edtConfirmarPin.setError("Os PINs não conferem");
                return;
            }

            prefs.setPin(novoPin);
            Toast.makeText(this, "PIN atualizado!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
