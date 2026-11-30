package br.edu.utfpr.duende;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RegraFormActivity extends AppCompatActivity {

    private Spinner spinnerApps, spinnerPersonagem;
    private EditText edtLimiteMinutos;
    private SwitchCompat switchRegraAtiva;
    private ImageView imgPreviewPersonagem;
    private Button btnSalvarRegra;
    private TextView txtTituloForm;

    private DuendeDbHelper dbHelper;
    private List<AppInfoItem> listaApps;
    private int idEdicao = -1;

    private static class AppInfoItem {
        String nome;
        String pacote;

        AppInfoItem(String nome, String pacote) {
            this.nome = nome;
            this.pacote = pacote;
        }

        @Override
        public String toString() {
            return nome;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_regra_form);

        dbHelper = new DuendeDbHelper(this);

        txtTituloForm = findViewById(R.id.txtTituloForm);
        spinnerApps = findViewById(R.id.spinnerApps);
        spinnerPersonagem = findViewById(R.id.spinnerPersonagem);
        edtLimiteMinutos = findViewById(R.id.edtLimiteMinutos);
        switchRegraAtiva = findViewById(R.id.switchRegraAtiva);
        imgPreviewPersonagem = findViewById(R.id.imgPreviewPersonagem);
        btnSalvarRegra = findViewById(R.id.btnSalvarRegra);

        imgPreviewPersonagem.setImageResource(R.drawable.ic_duende_placeholder);

        preencherSpinnerApps();
        preencherSpinnerPersonagens();

        if (getIntent().hasExtra("REGRA_ID")) {
            idEdicao = getIntent().getIntExtra("REGRA_ID", -1);
            carregarRegraParaEdicao(idEdicao);
        }

        btnSalvarRegra.setOnClickListener(v -> salvarFormulario());
    }

    private void preencherSpinnerApps() {
        listaApps = new ArrayList<>();
        PackageManager pm = getPackageManager();
        List<ApplicationInfo> instalados = pm.getInstalledApplications(PackageManager.GET_META_DATA);

        for (ApplicationInfo info : instalados) {
            if (pm.getLaunchIntentForPackage(info.packageName) != null
                    && !info.packageName.equals(getPackageName())) {
                String nomeApp = pm.getApplicationLabel(info).toString();
                listaApps.add(new AppInfoItem(nomeApp, info.packageName));
            }
        }
        Collections.sort(listaApps, (a, b) -> a.nome.compareToIgnoreCase(b.nome));

        ArrayAdapter<AppInfoItem> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, listaApps);
        spinnerApps.setAdapter(adapter);
    }

    private void preencherSpinnerPersonagens() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, Personagens.NOMES);
        spinnerPersonagem.setAdapter(adapter);

        // Mostra a imagem do personagem escolhido
        spinnerPersonagem.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                imgPreviewPersonagem.setImageResource(Personagens.imagem(Personagens.NOMES[position]));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    private void carregarRegraParaEdicao(int id) {
        AppRegra regra = dbHelper.buscarPorId(id);
        if (regra == null) return;

        txtTituloForm.setText("Editar Regra");
        edtLimiteMinutos.setText(String.valueOf(regra.getLimiteMinutos()));
        switchRegraAtiva.setChecked(regra.isAtivo());

        for (int i = 0; i < listaApps.size(); i++) {
            if (listaApps.get(i).pacote.equals(regra.getPackageName())) {
                spinnerApps.setSelection(i);
                spinnerApps.setEnabled(false);
                break;
            }
        }

        ArrayAdapter<String> adapterPers = (ArrayAdapter<String>) spinnerPersonagem.getAdapter();
        int posicao = adapterPers.getPosition(regra.getPersonagem());
        if (posicao >= 0) {
            spinnerPersonagem.setSelection(posicao);
        }
    }

    private void salvarFormulario() {
        if (listaApps.isEmpty()) {
            Toast.makeText(this, "Nenhum aplicativo encontrado.", Toast.LENGTH_SHORT).show();
            return;
        }

        String textoMinutos = edtLimiteMinutos.getText().toString().trim();
        if (textoMinutos.isEmpty()) {
            edtLimiteMinutos.setError("Digite o tempo limite em minutos");
            return;
        }

        int minutos;
        try {
            minutos = Integer.parseInt(textoMinutos);
        } catch (NumberFormatException e) {
            edtLimiteMinutos.setError("Valor numérico inválido");
            return;
        }

        if (minutos <= 0 || minutos > 1440) {
            edtLimiteMinutos.setError("Escolha um tempo entre 1 e 1440 minutos");
            return;
        }

        AppInfoItem appEscolhido = (AppInfoItem) spinnerApps.getSelectedItem();
        String personagemEscolhido = spinnerPersonagem.getSelectedItem().toString();
        boolean regraAtiva = switchRegraAtiva.isChecked();

        if (idEdicao == -1) {
            if (dbHelper.buscarPorPacote(appEscolhido.pacote) != null) {
                Toast.makeText(this, "Este aplicativo já possui uma regra cadastrada!", Toast.LENGTH_LONG).show();
                return;
            }
            AppRegra nova = new AppRegra(0, appEscolhido.pacote, appEscolhido.nome, minutos, personagemEscolhido, regraAtiva);
            dbHelper.cadastrarRegra(nova);
            Toast.makeText(this, "Regra salva!", Toast.LENGTH_SHORT).show();
        } else {
            AppRegra editada = new AppRegra(idEdicao, appEscolhido.pacote, appEscolhido.nome, minutos, personagemEscolhido, regraAtiva);
            dbHelper.atualizarRegra(editada);
            Toast.makeText(this, "Regra atualizada!", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
