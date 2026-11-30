package br.edu.utfpr.duende;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenciasManager {
    private static final String PREF_NAME = "duende_prefs";
    private static final String KEY_PIN = "pin_responsavel";
    private static final String KEY_ATIVO = "monitoramento_ativo";
    private static final String KEY_ULTIMO_APP = "ultimo_app_pausado";
    private static final String KEY_ULTIMO_TEMPO = "ultimo_tempo_pausa";

    private SharedPreferences prefs;

    public PreferenciasManager(Context context) {
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public String getPin() {
        return prefs.getString(KEY_PIN, "1234");
    }

    public void setPin(String novoPin) {
        prefs.edit().putString(KEY_PIN, novoPin).apply();
    }

    public boolean conferirPin(String pinDigitado) {
        if (pinDigitado == null) return false;
        return pinDigitado.equals(getPin());
    }

    public boolean isMonitoramentoAtivo() {
        return prefs.getBoolean(KEY_ATIVO, false);
    }

    public void setMonitoramentoAtivo(boolean ativo) {
        prefs.edit().putBoolean(KEY_ATIVO, ativo).apply();
    }

    // Dá 5 minutos de folga se o usuário escolher continuar usando o app
    public void salvarPausaTemporaria(String packageName) {
        prefs.edit()
                .putString(KEY_ULTIMO_APP, packageName)
                .putLong(KEY_ULTIMO_TEMPO, System.currentTimeMillis())
                .apply();
    }

    public boolean estaEmPausaTemporaria(String packageName) {
        String ultimoApp = prefs.getString(KEY_ULTIMO_APP, "");
        long tempoSalvo = prefs.getLong(KEY_ULTIMO_TEMPO, 0);
        long cincoMinutos = 5 * 60 * 1000;
        return packageName.equals(ultimoApp) && (System.currentTimeMillis() - tempoSalvo) < cincoMinutos;
    }
}
