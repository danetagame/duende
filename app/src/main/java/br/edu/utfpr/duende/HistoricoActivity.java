package br.edu.utfpr.duende;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class HistoricoActivity extends AppCompatActivity {

    private DuendeDbHelper dbHelper;
    private RecyclerView recyclerHistorico;
    private TextView txtHistVazio;
    private Button btnLimparHistorico;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historico);

        dbHelper = new DuendeDbHelper(this);
        recyclerHistorico = findViewById(R.id.recyclerHistorico);
        txtHistVazio = findViewById(R.id.txtHistVazio);
        btnLimparHistorico = findViewById(R.id.btnLimparHistorico);

        recyclerHistorico.setLayoutManager(new LinearLayoutManager(this));

        btnLimparHistorico.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Limpar Histórico")
                    .setMessage("Deseja apagar os registros salvos?")
                    .setPositiveButton("Apagar", (dialog, which) -> {
                        dbHelper.limparHistorico();
                        carregarLista();
                        Toast.makeText(this, "Histórico limpo.", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });

        carregarLista();
    }

    private void carregarLista() {
        List<EventoIntervencao> eventos = dbHelper.listarHistorico();
        if (eventos.isEmpty()) {
            txtHistVazio.setVisibility(View.VISIBLE);
            recyclerHistorico.setVisibility(View.GONE);
        } else {
            txtHistVazio.setVisibility(View.GONE);
            recyclerHistorico.setVisibility(View.VISIBLE);
            recyclerHistorico.setAdapter(new HistoricoAdapter(this, eventos));
        }
    }
}
