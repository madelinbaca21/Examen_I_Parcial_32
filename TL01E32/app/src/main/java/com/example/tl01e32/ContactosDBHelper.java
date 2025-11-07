package com.example.tl01e32;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class ContactosDBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "contactos_db";
    private static final int DB_VERSION = 1;

    public static final String TABLE = "contactos";
    public static final String COL_ID = "id";
    public static final String COL_PAIS = "pais";
    public static final String COL_NOMBRE = "nombre";
    public static final String COL_TELEFONO = "telefono";
    public static final String COL_NOTA = "nota";
    public static final String COL_IMAGEN = "imagen_uri";

    public ContactosDBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_PAIS + " TEXT," +
                COL_NOMBRE + " TEXT," +
                COL_TELEFONO + " TEXT," +
                COL_NOTA + " TEXT," +
                COL_IMAGEN + " TEXT" +
                ")";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    public long addContacto(Contacto c) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_PAIS, c.getPais());
        cv.put(COL_NOMBRE, c.getNombre());
        cv.put(COL_TELEFONO, c.getTelefono());
        cv.put(COL_NOTA, c.getNota());
        cv.put(COL_IMAGEN, c.getImagenUri());
        long id = db.insert(TABLE, null, cv);
        db.close();
        return id;
    }

    public ArrayList<Contacto> getAllContactos() {
        ArrayList<Contacto> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE + " ORDER BY " + COL_NOMBRE + " COLLATE NOCASE", null);
        if (cursor.moveToFirst()) {
            do {
                Contacto c = new Contacto(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_PAIS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NOMBRE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TELEFONO)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTA)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGEN))
                );
                lista.add(c);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    public int updateContacto(Contacto c) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_PAIS, c.getPais());
        cv.put(COL_NOMBRE, c.getNombre());
        cv.put(COL_TELEFONO, c.getTelefono());
        cv.put(COL_NOTA, c.getNota());
        cv.put(COL_IMAGEN, c.getImagenUri());
        int rows = db.update(TABLE, cv, COL_ID + "=?", new String[]{String.valueOf(c.getId())});
        db.close();
        return rows;
    }

    public int deleteContacto(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }
}
