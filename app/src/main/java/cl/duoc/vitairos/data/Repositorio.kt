package cl.duoc.vitairos.data

/** Capa de acceso a datos: los ViewModels hablan con esta clase y no directamente con los DAOs. */
class Repositorio(db: AppDatabase) {
    private val usuarios = db.usuarioDao()
    private val checkins = db.checkInDao()
    private val citas = db.citaDao()

    suspend fun registrar(u: Usuario) = usuarios.insertar(u)
    suspend fun usuario(email: String) = usuarios.buscar(email)
    suspend fun guardarUsuario(u: Usuario) = usuarios.actualizar(u)

    fun checkins(email: String) = checkins.listar(email)
    suspend fun guardarCheckIn(c: CheckIn) { if (c.id == 0) checkins.insertar(c) else checkins.actualizar(c) }
    suspend fun borrarCheckIn(c: CheckIn) = checkins.borrar(c)

    fun citas(email: String) = citas.listar(email)
    fun citasProfesional(desde: Long) = citas.todas(desde)
    suspend fun guardarCita(c: Cita) { if (c.id == 0) citas.insertar(c) else citas.actualizar(c) }
}
