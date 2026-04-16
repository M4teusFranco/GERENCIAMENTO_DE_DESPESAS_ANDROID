package com.example.despesas_ac1;

import android.content.ContentValues;import android.content.Context;import android.database.Cursor;import android.database.sqlite.SQLiteDatabase;import android.database.sqlite.SQLiteOpenHelper;

import java.time.format.DateTimeParseException;

public class BancoHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "bancoSimulado.db";
    private static final int DATABASE_VERSION = 1;
    // Nome da tabela e colunas – Para o caso de tabela única
    private static final String TABLE_NAME = "despesas";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_DESCRICAO = "descricao";
    private static final String COLUMN_VALOR = "valor";
    private static final String COLUMN_DATA = "data";
    private static final String COLUMN_CATEGORIA = "categoria";
    private static final String COLUMN_FORMAPGTO = "formaPgto";
    private static final String COLUMN_PAGO = "foiPago";

    public BancoHelper(Context context)
    {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_DESCRICAO + " TEXT, "
                + COLUMN_VALOR + " TEXT, "
                + COLUMN_DATA + " TEXT, "
                + COLUMN_CATEGORIA + " TEXT, "
                + COLUMN_FORMAPGTO + " TEXT, "
                + COLUMN_PAGO + " TEXT)";
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public long inserirDespesa(String descricao, String valor, String data, String categoria, String formaPgto, String foiPago)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DESCRICAO, descricao);
        values.put(COLUMN_VALOR, valor);
        values.put(COLUMN_DATA, data);
        values.put(COLUMN_CATEGORIA, categoria);
        values.put(COLUMN_FORMAPGTO, formaPgto);
        values.put(COLUMN_PAGO, foiPago);
        return db.insert(TABLE_NAME, null, values);
    }

    public Cursor listarDespesas()
    {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME, null);
    }

    public int atualizarDespesa(int id, String descricao, String valor, String data, String categoria, String formaPgto, String foiPago)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DESCRICAO, descricao);
        values.put(COLUMN_VALOR, valor);
        values.put(COLUMN_DATA, data);
        values.put(COLUMN_CATEGORIA, categoria);
        values.put(COLUMN_FORMAPGTO, formaPgto);
        values.put(COLUMN_PAGO, foiPago);
        return db.update(TABLE_NAME, values, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
    }

    public int excluirDespesas(int id)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_NAME, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
    }
}

