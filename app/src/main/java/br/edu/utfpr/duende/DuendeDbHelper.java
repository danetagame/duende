package br.edu.utfpr.duende;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DuendeDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "duende_local.db";
    private static final int DB_VERSION = 1;

    // Tabela de regras dos aplicativos
    public static final String TABELA_REGRAS = "regras";
    public static final String COL_ID = "id";
    public static final String COL_PACKAGE = "package_name";
    public static final String COL_APP_NAME = "app_name";
    public static final String COL_LIMITE = "limite_minutos";
    public static final String COL_PERSONAGEM = "personagem";
    public static final String COL_ATIVO = "ativo";

    // Tabela de histórico de aparições do Duende
    public static final String TABELA_HISTORICO = "historico";
    public static final String COL_HIST_ID = "id";
    public static final String COL_HIST_APP = "app_name";
    public static final String COL_HIST_DATA = "data_hora";
    public static final String COL_HIST_MINUTOS = "minutos_usados";
    public static final String COL_HIST_PERSONAGEM = "personagem";
    public static final String COL_HIST_ACAO = "acao_usuario";

    public DuendeDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sqlRegras = "CREATE TABLE " + TABELA_REGRAS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_PACKAGE + " TEXT UNIQUE NOT NULL, " +
                COL_APP_NAME + " TEXT NOT NULL, " +
                COL_LIMITE + " INTEGER NOT NULL, " +
                COL_PERSONAGEM + " TEXT NOT NULL, " +
                COL_ATIVO + " INTEGER DEFAULT 1)";

        String sqlHistorico = "CREATE TABLE " + TABELA_HISTORICO + " (" +
                COL_HIST_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_HIST_APP + " TEXT NOT NULL, " +
                COL_HIST_DATA + " TEXT NOT NULL, " +
                COL_HIST_MINUTOS + " INTEGER NOT NULL, " +
                COL_HIST_PERSONAGEM + " TEXT NOT NULL, " +
                COL_HIST_ACAO + " TEXT NOT NULL)";

        db.execSQL(sqlRegras);
        db.execSQL(sqlHistorico);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABELA_REGRAS);
        db.execSQL("DROP TABLE IF EXISTS " + TABELA_HISTORICO);
        onCreate(db);
    }

    // --- CRUD: Regras ---

    public long cadastrarRegra(AppRegra regra) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put(COL_PACKAGE, regra.getPackageName());
        valores.put(COL_APP_NAME, regra.getAppName());
        valores.put(COL_LIMITE, regra.getLimiteMinutos());
        valores.put(COL_PERSONAGEM, regra.getPersonagem());
        valores.put(COL_ATIVO, regra.isAtivo() ? 1 : 0);

        long idGerado = db.insert(TABELA_REGRAS, null, valores);
        db.close();
        return idGerado;
    }

    public List<AppRegra> listarRegras() {
        List<AppRegra> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABELA_REGRAS, null, null, null, null, null, COL_APP_NAME + " ASC");

        if (cursor.moveToFirst()) {
            do {
                AppRegra regra = new AppRegra();
                regra.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                regra.setPackageName(cursor.getString(cursor.getColumnIndexOrThrow(COL_PACKAGE)));
                regra.setAppName(cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_NAME)));
                regra.setLimiteMinutos(cursor.getInt(cursor.getColumnIndexOrThrow(COL_LIMITE)));
                regra.setPersonagem(cursor.getString(cursor.getColumnIndexOrThrow(COL_PERSONAGEM)));
                regra.setAtivo(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ATIVO)) == 1);
                lista.add(regra);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    public AppRegra buscarPorPacote(String packageName) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABELA_REGRAS, null, COL_PACKAGE + " = ?",
                new String[]{packageName}, null, null, null);

        AppRegra regra = null;
        if (cursor.moveToFirst()) {
            regra = new AppRegra();
            regra.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
            regra.setPackageName(cursor.getString(cursor.getColumnIndexOrThrow(COL_PACKAGE)));
            regra.setAppName(cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_NAME)));
            regra.setLimiteMinutos(cursor.getInt(cursor.getColumnIndexOrThrow(COL_LIMITE)));
            regra.setPersonagem(cursor.getString(cursor.getColumnIndexOrThrow(COL_PERSONAGEM)));
            regra.setAtivo(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ATIVO)) == 1);
        }
        cursor.close();
        db.close();
        return regra;
    }

    public AppRegra buscarPorId(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABELA_REGRAS, null, COL_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);

        AppRegra regra = null;
        if (cursor.moveToFirst()) {
            regra = new AppRegra();
            regra.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
            regra.setPackageName(cursor.getString(cursor.getColumnIndexOrThrow(COL_PACKAGE)));
            regra.setAppName(cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_NAME)));
            regra.setLimiteMinutos(cursor.getInt(cursor.getColumnIndexOrThrow(COL_LIMITE)));
            regra.setPersonagem(cursor.getString(cursor.getColumnIndexOrThrow(COL_PERSONAGEM)));
            regra.setAtivo(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ATIVO)) == 1);
        }
        cursor.close();
        db.close();
        return regra;
    }

    public int atualizarRegra(AppRegra regra) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put(COL_LIMITE, regra.getLimiteMinutos());
        valores.put(COL_PERSONAGEM, regra.getPersonagem());
        valores.put(COL_ATIVO, regra.isAtivo() ? 1 : 0);

        int linhasAfetadas = db.update(TABELA_REGRAS, valores, COL_ID + " = ?",
                new String[]{String.valueOf(regra.getId())});
        db.close();
        return linhasAfetadas;
    }

    public void removerRegra(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABELA_REGRAS, COL_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    // --- Histórico ---

    public void registrarIntervencao(EventoIntervencao evento) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put(COL_HIST_APP, evento.getAppName());
        valores.put(COL_HIST_DATA, evento.getDataHora());
        valores.put(COL_HIST_MINUTOS, evento.getMinutosUsados());
        valores.put(COL_HIST_PERSONAGEM, evento.getPersonagem());
        valores.put(COL_HIST_ACAO, evento.getAcaoUsuario());

        db.insert(TABELA_HISTORICO, null, valores);
        db.close();
    }

    public List<EventoIntervencao> listarHistorico() {
        List<EventoIntervencao> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABELA_HISTORICO, null, null, null, null, null, COL_HIST_ID + " DESC");

        if (cursor.moveToFirst()) {
            do {
                EventoIntervencao ev = new EventoIntervencao();
                ev.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_HIST_ID)));
                ev.setAppName(cursor.getString(cursor.getColumnIndexOrThrow(COL_HIST_APP)));
                ev.setDataHora(cursor.getString(cursor.getColumnIndexOrThrow(COL_HIST_DATA)));
                ev.setMinutosUsados(cursor.getInt(cursor.getColumnIndexOrThrow(COL_HIST_MINUTOS)));
                ev.setPersonagem(cursor.getString(cursor.getColumnIndexOrThrow(COL_HIST_PERSONAGEM)));
                ev.setAcaoUsuario(cursor.getString(cursor.getColumnIndexOrThrow(COL_HIST_ACAO)));
                lista.add(ev);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    public void limparHistorico() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABELA_HISTORICO, null, null);
        db.close();
    }
}
