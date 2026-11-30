package br.edu.utfpr.duende;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private DuendeDbHelper dbHelper;
    private PreferenciasManager prefs;

    private MaterialCardView cardPermissoes;
    private Button btnPermissaoUso, btnPermissaoOverlay, btnHistorico, btnConfigPin;
    private SwitchCompat switchMonitoramento;
    private RecyclerView recyclerRegras;
    private TextView txtVazio;
    private FloatingActionButton fabNovaRegra;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DuendeDbHelper(this);
        prefs = new PreferenciasManager(this);

        cardPermissoes = findViewById(R.id.cardPermissoes);
        btnPermissaoUso = findViewById(R.id.btnPermissaoUso);
        btnPermissaoOverlay = findViewById(R.id.btnPermissaoOverlay);
        btnHistorico = findViewById(R.id.btnHistorico);
        btnConfigPin = findViewById(R.id.btnConfigPin);
        switchMonitoramento = findViewById(R.id.switchMonitoramento);
        recyclerRegras = findViewById(R.id.recyclerRegras);
        txtVazio = findViewById(R.id.txtVazio);
        fabNovaRegra = findViewById(R.id.fabNovaRegra);

        recyclerRegras.setLayoutManager(new LinearLayoutManager(this));

        btnPermissaoUso.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));

        btnPermissaoOverlay.setOnClickListener(v -> {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        });

        switchMonitoramento.setChecked(prefs.isMonitoramentoAtivo());
        switchMonitoramento.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!buttonView.isPressed()) return;

            if (isChecked) {
                if (!temTodasPermissoes()) {
                    buttonView.setChecked(false);
                    Toast.makeText(this, "Libere as permissões acima antes de ativar.", Toast.LENGTH_LONG).show();
                    return;
                }
                prefs.setMonitoramentoAtivo(true);
                iniciarServico();
                Toast.makeText(this, "Duende ativado!", Toast.LENGTH_SHORT).show();
            } else {
                // Volta para marcado enquanto valida o PIN
                switchMonitoramento.setChecked(true);
                pedirPin(() -> {
                    prefs.setMonitoramentoAtivo(false);
                    switchMonitoramento.setChecked(false);
                    stopService(new Intent(this, MonitoramentoService.class));
                    Toast.makeText(this, "Monitoramento pausado.", Toast.LENGTH_SHORT).show();
                });
            }
        });

        fabNovaRegra.setOnClickListener(v ->
                pedirPin(() -> startActivity(new Intent(this, RegraFormActivity.class))));

        btnHistorico.setOnClickListener(v ->
                startActivity(new Intent(this, HistoricoActivity.class)));

        btnConfigPin.setOnClickListener(v ->
                pedirPin(() -> startActivity(new Intent(this, ConfigPinActivity.class))));
    }

    @Override
    protected void onResume() {
        super.onResume();
        atualizarCardPermissoes();
        atualizarListaRegras();
        if (prefs.isMonitoramentoAtivo() && temTodasPermissoes()) {
            iniciarServico();
        }
    }

    private boolean temTodasPermissoes() {
        return UsageStatsHelper.temPermissaoDeUso(this) && Settings.canDrawOverlays(this);
    }

    private void atualizarCardPermissoes() {
        boolean usoOk = UsageStatsHelper.temPermissaoDeUso(this);
        boolean overlayOk = Settings.canDrawOverlays(this);

        if (usoOk && overlayOk) {
            cardPermissoes.setVisibility(View.GONE);
        } else {
            cardPermissoes.setVisibility(View.VISIBLE);
            btnPermissaoUso.setEnabled(!usoOk);
            btnPermissaoUso.setText(usoOk ? "Acesso de Uso Liberado" : "1. Liberar Acesso de Uso");
            btnPermissaoOverlay.setEnabled(!overlayOk);
            btnPermissaoOverlay.setText(overlayOk ? "Sobreposição Liberada" : "2. Liberar Sobreposição");
        }
    }

    private void iniciarServico() {
        Intent intent = new Intent(this, MonitoramentoService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }
    }

    private void atualizarListaRegras() {
        List<AppRegra> regras = dbHelper.listarRegras();
        if (regras.isEmpty()) {
            txtVazio.setVisibility(View.VISIBLE);
            recyclerRegras.setVisibility(View.GONE);
        } else {
            txtVazio.setVisibility(View.GONE);
            recyclerRegras.setVisibility(View.VISIBLE);
            RegraAdapter adapter = new RegraAdapter(this, regras, new RegraAdapter.AcaoRegraListener() {
                @Override
                public void onEditarClick(AppRegra regra) {
                    pedirPin(() -> {
                        Intent intent = new Intent(MainActivity.this, RegraFormActivity.class);
                        intent.putExtra("REGRA_ID", regra.getId());
                        startActivity(intent);
                    });
                }

                @Override
                public void onExcluirClick(AppRegra regra) {
                    pedirPin(() -> confirmarExclusao(regra));
                }
            });
            recyclerRegras.setAdapter(adapter);
        }
    }

    private void confirmarExclusao(AppRegra regra) {
        new AlertDialog.Builder(this)
                .setTitle("Remover Regra")
                .setMessage("Deseja excluir o limite configurado para " + regra.getAppName() + "?")
                .setPositiveButton("Excluir", (dialog, which) -> {
                    dbHelper.removerRegra(regra.getId());
                    atualizarListaRegras();
                    Toast.makeText(this, "Regra removida.", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void pedirPin(Runnable acaoLiberada) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Área Protegida");
        builder.setMessage("Informe o PIN de 4 dígitos (padrão inicial: 1234):");

        final EditText campoPin = new EditText(this);
        campoPin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        campoPin.setHint("****");
        builder.setView(campoPin);

        builder.setPositiveButton("Entrar", (dialog, which) -> {
            String digitado = campoPin.getText().toString().trim();
            if (prefs.conferirPin(digitado)) {
                acaoLiberada.run();
            } else {
                Toast.makeText(this, "PIN incorreto.", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }
}
