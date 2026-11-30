package br.edu.utfpr.duende;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MonitoramentoService extends Service {

    private static final String CHANNEL_ID = "canal_duende_monitor";
    private Handler handler;
    private Runnable tarefaVerificacao;
    private WindowManager windowManager;
    private View telaDuende;
    private boolean duendeVisivel = false;

    private DuendeDbHelper dbHelper;
    private PreferenciasManager prefs;

    @Override
    public void onCreate() {
        super.onCreate();
        dbHelper = new DuendeDbHelper(this);
        prefs = new PreferenciasManager(this);
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        criarCanalNotificacao();

        Notification notificacao = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Duende em execução")
                .setContentText("Acompanhando os limites de tempo de tela.")
                .setSmallIcon(R.drawable.ic_duende_placeholder)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();

        startForeground(1, notificacao);

        handler = new Handler(Looper.getMainLooper());
        tarefaVerificacao = new Runnable() {
            @Override
            public void run() {
                checarAplicativoAtual();
                handler.postDelayed(this, 4000);
            }
        };
        handler.post(tarefaVerificacao);
    }

    private void checarAplicativoAtual() {
        if (duendeVisivel || !prefs.isMonitoramentoAtivo()) return;
        if (!UsageStatsHelper.temPermissaoDeUso(this) || !Settings.canDrawOverlays(this)) return;

        String pacoteAtual = UsageStatsHelper.getAppEmPrimeiroPlano(this);
        if (pacoteAtual == null || pacoteAtual.equals(getPackageName())) return;
        if (prefs.estaEmPausaTemporaria(pacoteAtual)) return;

        AppRegra regra = dbHelper.buscarPorPacote(pacoteAtual);
        if (regra != null && regra.isAtivo()) {
            int minutosHoje = UsageStatsHelper.getMinutosUsadosHoje(this, pacoteAtual);
            if (minutosHoje >= regra.getLimiteMinutos()) {
                abrirIntervencaoDuende(regra, minutosHoje);
            }
        }
    }

    private void abrirIntervencaoDuende(AppRegra regra, int minutosHoje) {
        if (duendeVisivel) return;

        LayoutInflater inflater = LayoutInflater.from(this);
        telaDuende = inflater.inflate(R.layout.overlay_duende, null);

        int tipoJanela = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                tipoJanela,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.CENTER;

        ImageView imgPersonagem = telaDuende.findViewById(R.id.imgOverlayPersonagem);
        TextView txtTitulo = telaDuende.findViewById(R.id.txtOverlayTitulo);
        TextView txtMensagem = telaDuende.findViewById(R.id.txtOverlayMensagem);
        Button btnEncerrar = telaDuende.findViewById(R.id.btnOverlayEncerrar);
        Button btnProsseguir = telaDuende.findViewById(R.id.btnOverlayProsseguir);

        imgPersonagem.setImageResource(Personagens.imagem(regra.getPersonagem()));
        txtTitulo.setText(regra.getPersonagem() + " deu as caras!");
        txtMensagem.setText("Você já usou o " + regra.getAppName() + " por " + minutosHoje +
                " min hoje (seu limite era " + regra.getLimiteMinutos() + " min). Vamos dar um tempo?");

        btnEncerrar.setOnClickListener(v -> {
            salvarNoHistorico(regra, minutosHoje, "Encerrou sessão");
            fecharIntervencao();
            Intent irParaHome = new Intent(Intent.ACTION_MAIN);
            irParaHome.addCategory(Intent.CATEGORY_HOME);
            irParaHome.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(irParaHome);
        });

        btnProsseguir.setOnClickListener(v -> {
            salvarNoHistorico(regra, minutosHoje, "Continuou por 5 min");
            prefs.salvarPausaTemporaria(regra.getPackageName());
            fecharIntervencao();
        });

        windowManager.addView(telaDuende, params);
        duendeVisivel = true;
    }

    private void salvarNoHistorico(AppRegra regra, int minutosHoje, String escolha) {
        String dataHora = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        EventoIntervencao evento = new EventoIntervencao(
                0,
                regra.getAppName(),
                dataHora,
                minutosHoje,
                regra.getPersonagem(),
                escolha
        );
        dbHelper.registrarIntervencao(evento);
    }

    private void fecharIntervencao() {
        if (duendeVisivel && telaDuende != null) {
            windowManager.removeView(telaDuende);
            telaDuende = null;
            duendeVisivel = false;
        }
    }

    private void criarCanalNotificacao() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canal = new NotificationChannel(
                    CHANNEL_ID,
                    "Monitoramento do Duende",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(canal);
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (handler != null && tarefaVerificacao != null) {
            handler.removeCallbacks(tarefaVerificacao);
        }
        fecharIntervencao();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
