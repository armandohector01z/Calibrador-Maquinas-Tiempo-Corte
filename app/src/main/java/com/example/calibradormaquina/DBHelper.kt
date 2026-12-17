package com.example.calibradormaquina

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DBHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "HistorialMaquina.db"
        private const val DATABASE_VERSION = 2
        private const val TABLE_NAME = "historial"

        private const val KEY_ID = "id"
        private const val KEY_IDENTIFICADOR = "identificador"
        private const val KEY_LARGO_ACTUAL = "largo_actual"
        private const val KEY_TIEMPO_ACTUAL = "tiempo_actual"
        private const val KEY_LARGO_DESEADO = "largo_deseado"
        private const val KEY_TIEMPO_CALCULADO = "tiempo_calculado"
        private const val KEY_FECHA = "fecha"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTable = ("CREATE TABLE $TABLE_NAME ("
                + "$KEY_ID INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "$KEY_IDENTIFICADOR TEXT,"
                + "$KEY_LARGO_ACTUAL REAL,"
                + "$KEY_TIEMPO_ACTUAL REAL,"
                + "$KEY_LARGO_DESEADO REAL,"
                + "$KEY_TIEMPO_CALCULADO REAL,"
                + "$KEY_FECHA TEXT)")
        db?.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun insertarCalculo(
        identificador: String,
        largoAct: Double,
        tiempoAct: Double,
        largoDes: Double,
        tiempoCalc: Double
    ): Boolean {
        val db = this.writableDatabase
        val values = ContentValues()

        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val fechaActual = sdf.format(Date())

        values.put(KEY_IDENTIFICADOR, identificador)
        values.put(KEY_LARGO_ACTUAL, largoAct)
        values.put(KEY_TIEMPO_ACTUAL, tiempoAct)
        values.put(KEY_LARGO_DESEADO, largoDes)
        values.put(KEY_TIEMPO_CALCULADO, tiempoCalc)
        values.put(KEY_FECHA, fechaActual)

        val resultado = db.insert(TABLE_NAME, null, values)
        db.close()
        return resultado != -1L
    }

    fun obtenerHistorial(filtro: String = ""): List<Calibracion> {
        val lista = ArrayList<Calibracion>()
        val db = this.readableDatabase
        val cursor = if (filtro.isBlank()) {
            db.rawQuery("SELECT * FROM $TABLE_NAME ORDER BY $KEY_ID DESC", null)
        } else {
            db.rawQuery(
                "SELECT * FROM $TABLE_NAME WHERE $KEY_IDENTIFICADOR LIKE ? ORDER BY $KEY_ID DESC",
                arrayOf("%$filtro%")
            )
        }

        if (cursor.moveToFirst()) {
            do {
                lista.add(
                    Calibracion(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)),
                        identificador = cursor.getString(cursor.getColumnIndexOrThrow(KEY_IDENTIFICADOR)) ?: "",
                        largoActual = cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_LARGO_ACTUAL)),
                        tiempoActual = cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_TIEMPO_ACTUAL)),
                        largoDeseado = cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_LARGO_DESEADO)),
                        tiempoCalculado = cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_TIEMPO_CALCULADO)),
                        fecha = cursor.getString(cursor.getColumnIndexOrThrow(KEY_FECHA))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return lista
    }

    fun eliminarRegistro(id: Int) {
        val db = this.writableDatabase
        db.delete(TABLE_NAME, "$KEY_ID = ?", arrayOf(id.toString()))
        db.close()
    }
}
