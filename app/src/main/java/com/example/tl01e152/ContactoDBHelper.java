package com.example.tl01e152;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class ContactoDBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "contactos.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE = "contactos";

    public ContactoDBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE " + TABLE + " (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "pais TEXT, " +
                        "nombre TEXT, " +
                        "telefono TEXT, " +
                        "nota TEXT, " +
                        "imagen TEXT" +
                        ")"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    // INSERTAR CONTACTO
    public boolean insertarContacto(String pais, String nombre, String telefono, String nota, String imagen) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("pais", pais);
        values.put("nombre", nombre);
        values.put("telefono", telefono);
        values.put("nota", nota);
        values.put("imagen", imagen);

        long result = db.insert(TABLE, null, values);

        return result != -1;
    }

    // OBTENER CONTACTOS
    public ArrayList<String> obtenerContactos() {

        ArrayList<String> lista = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE, null);

        if (cursor.moveToFirst()) {
            do {
                String contacto =
                        cursor.getString(1) + " - " +
                                cursor.getString(2) + " - " +
                                cursor.getString(3) + " - " +
                                cursor.getString(4);

                lista.add(contacto);

            } while (cursor.moveToNext());
        }

        cursor.close();
        return lista;
    }
    public boolean eliminarContactoPorNombre(String nombre) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                TABLE,
                "nombre = ?",
                new String[]{nombre}
        );

        return result > 0;
    }
    public boolean actualizarContacto(String nombreOriginal, String pais, String nombre, String telefono, String nota) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("pais", pais);
        values.put("nombre", nombre);
        values.put("telefono", telefono);
        values.put("nota", nota);

        int result = db.update(
                TABLE,
                values,
                "nombre = ?",
                new String[]{nombreOriginal}
        );

        return result > 0;
    }
}