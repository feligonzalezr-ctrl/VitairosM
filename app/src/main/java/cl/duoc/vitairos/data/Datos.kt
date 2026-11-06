package cl.duoc.vitairos.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey val email: String,
    val alias: String,
    val claveHash: String,
    val rol: String = "PERSONA",
    val contacto: String = "",
    val pinHash: String? = null,
    val recCheckinOn: Boolean = true,
    val recHora: Int = 20,
    val recMinuto: Int = 0,
    val recCitaOn: Boolean = true
)

@Entity(tableName = "checkins")
data class CheckIn(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val usuarioEmail: String,
    val animo: Int,
    val categoria: String? = null,
    val etiquetas: String = "",
    val energia: Int? = null,
    val nota: String? = null,
    val fecha: Long,
    val actualizadoEn: Long? = null
)

@Entity(tableName = "citas")
data class Cita(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val usuarioEmail: String,
    val profesionalId: Int,
    val bloque: String,
    val fechaMs: Long,
    val motivo: String,
    val autorizaGuia: Boolean,
    val estado: String
)

data class CitaAlias(@Embedded val cita: Cita, val alias: String, val checkins7: Int)

@Dao
interface UsuarioDao {
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insertar(u: Usuario)
    @Query("SELECT * FROM usuarios WHERE email = :email LIMIT 1") suspend fun buscar(email: String): Usuario?
    @Update suspend fun actualizar(u: Usuario)
}

@Dao
interface CheckInDao {
    @Query("SELECT * FROM checkins WHERE usuarioEmail = :email ORDER BY fecha DESC")
    fun listar(email: String): Flow<List<CheckIn>>
    @Insert suspend fun insertar(c: CheckIn)
    @Update suspend fun actualizar(c: CheckIn)
    @Delete suspend fun borrar(c: CheckIn)
}

@Dao
interface CitaDao {
    @Query("SELECT * FROM citas WHERE usuarioEmail = :email ORDER BY fechaMs")
    fun listar(email: String): Flow<List<Cita>>

    @Query("SELECT c.*, u.alias AS alias, (SELECT COUNT(*) FROM checkins k WHERE k.usuarioEmail = c.usuarioEmail AND k.fecha >= :desde) AS checkins7 FROM citas c JOIN usuarios u ON u.email = c.usuarioEmail ORDER BY c.fechaMs")
    fun todas(desde: Long): Flow<List<CitaAlias>>

    @Insert suspend fun insertar(c: Cita)
    @Update suspend fun actualizar(c: Cita)
}

@Database(entities = [Usuario::class, CheckIn::class, Cita::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun checkInDao(): CheckInDao
    abstract fun citaDao(): CitaDao

    companion object {
        @Volatile private var instancia: AppDatabase? = null
        fun get(context: Context): AppDatabase = instancia ?: synchronized(this) {
            instancia ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "vitairos.db")
                .build().also { instancia = it }
        }
    }
}
