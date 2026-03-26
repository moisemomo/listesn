package sn.dev.listesn.data.repository


import kotlinx.coroutines.flow.Flow
import sn.dev.listesn.data.local.UserDao
import sn.dev.listesn.data.model.User
import sn.dev.listesn.data.remote.UsersApi
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UsersRepository @Inject constructor(
    private val dao: UserDao,
    private val api: UsersApi,
) {
    // L'UI observe toujours Room — jamais l'API directement
    val users: Flow<List<User>> = dao.getAll()

    fun getUserById(id: Int) = dao.getById(id)

    // Appelé au démarrage ou au pull-to-refresh
    suspend fun sync() {
        val fresh = api.getUsers()
        //dao.deleteAll()
        dao.insertAll(fresh)
    }
}