package mx.edu.utez.examenrecupera.model.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppDatabase private constructor(context: Context) :
    SQLiteOpenHelper(context.applicationContext, "fuerza_g_db", null, 1), FuerzaGDao {

    private val _historial = MutableStateFlow<List<FuerzaGEntity>>(emptyList())

    init {
        recargarHistorial()
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE eventos_fuerza_g (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                valorG REAL NOT NULL,
                umbralConfigurado REAL NOT NULL,
                timestamp INTEGER NOT NULL,
                sincronizado INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS eventos_fuerza_g")
        onCreate(db)
    }

    override suspend fun insertarEvento(evento: FuerzaGEntity) {
        val values = ContentValues().apply {
            put("valorG", evento.valorG)
            put("umbralConfigurado", evento.umbralConfigurado)
            put("timestamp", evento.timestamp)
            put("sincronizado", if (evento.sincronizado) 1 else 0)
        }
        writableDatabase.insert("eventos_fuerza_g", null, values)
        recargarHistorial()
    }

    override fun obtenerHistorial(): Flow<List<FuerzaGEntity>> = _historial.asStateFlow()

    private fun recargarHistorial() {
        val lista = mutableListOf<FuerzaGEntity>()
        val cursor = readableDatabase.rawQuery(
            "SELECT id, valorG, umbralConfigurado, timestamp, sincronizado FROM eventos_fuerza_g ORDER BY timestamp DESC",
            null
        )
        cursor.use {
            while (it.moveToNext()) {
                lista.add(
                    FuerzaGEntity(
                        id = it.getInt(0),
                        valorG = it.getFloat(1),
                        umbralConfigurado = it.getFloat(2),
                        timestamp = it.getLong(3),
                        sincronizado = it.getInt(4) == 1
                    )
                )
            }
        }
        _historial.value = lista
    }

    fun fuerzaGDao(): FuerzaGDao = this

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                AppDatabase(context).also { INSTANCE = it }
            }
        }
    }
}