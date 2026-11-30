package br.edu.utfpr.duende;

import android.app.AppOpsManager;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.os.Process;

import java.util.Calendar;
import java.util.List;

public class UsageStatsHelper {

    // Janela usada para descobrir qual app está na tela agora
    private static final long JANELA_APP_ATUAL_MS = 60L * 60L * 1000L;

    public static boolean temPermissaoDeUso(Context context) {
        AppOpsManager appOps = (AppOpsManager) context.getSystemService(Context.APP_OPS_SERVICE);
        if (appOps == null) return false;
        int modo = appOps.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(), context.getPackageName());
        return modo == AppOpsManager.MODE_ALLOWED;
    }

    private static long inicioDoDia() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    public static int getMinutosUsadosHoje(Context context, String packageName) {
        UsageStatsManager usm = (UsageStatsManager) context.getSystemService(Context.USAGE_STATS_SERVICE);
        if (usm == null) return 0;

        long agora = System.currentTimeMillis();
        long inicio = inicioDoDia();

        // 1) Total que o Android já consolidou (só conta quando o app sai da tela)
        long totalEstatisticas = 0;
        List<UsageStats> stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, inicio, agora);
        if (stats != null) {
            for (UsageStats item : stats) {
                if (item.getPackageName().equals(packageName)) {
                    totalEstatisticas += item.getTotalTimeInForeground();
                }
            }
        }

        // 2) Total calculado pelos eventos, incluindo a sessão que ainda está aberta
        long totalEventos = 0;
        long inicioSessao = -1;
        UsageEvents eventos = usm.queryEvents(inicio, agora);
        UsageEvents.Event evento = new UsageEvents.Event();
        while (eventos != null && eventos.hasNextEvent()) {
            eventos.getNextEvent(evento);
            if (!packageName.equals(evento.getPackageName())) continue;

            int tipo = evento.getEventType();
            if (tipo == UsageEvents.Event.ACTIVITY_RESUMED) {
                if (inicioSessao < 0) inicioSessao = evento.getTimeStamp();
            } else if (tipo == UsageEvents.Event.ACTIVITY_PAUSED
                    || tipo == UsageEvents.Event.ACTIVITY_STOPPED) {
                if (inicioSessao >= 0) {
                    totalEventos += evento.getTimeStamp() - inicioSessao;
                    inicioSessao = -1;
                }
            }
        }
        if (inicioSessao >= 0) {
            totalEventos += agora - inicioSessao;
        }

        long total = Math.max(totalEstatisticas, totalEventos);
        return (int) (total / 60000);
    }

    public static String getAppEmPrimeiroPlano(Context context) {
        UsageStatsManager usm = (UsageStatsManager) context.getSystemService(Context.USAGE_STATS_SERVICE);
        if (usm == null) return null;

        long agora = System.currentTimeMillis();
        UsageEvents eventos = usm.queryEvents(agora - JANELA_APP_ATUAL_MS, agora);
        UsageEvents.Event evento = new UsageEvents.Event();
        String appAtual = null;

        while (eventos != null && eventos.hasNextEvent()) {
            eventos.getNextEvent(evento);
            if (evento.getEventType() == UsageEvents.Event.ACTIVITY_RESUMED) {
                appAtual = evento.getPackageName();
            }
        }
        return appAtual;
    }
}
