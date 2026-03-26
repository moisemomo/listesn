package sn.dev.listesn.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import sn.dev.listesn.data.model.User

@Dao
interface UserDao {

    @Query("SELECT * FROM users ORDER BY lastname ASC")
    fun getAll(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE id = :id")
    fun getById(id: Int): Flow<User?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(users: List<User>)

    @Query("DELETE FROM users")
    suspend fun deleteAll()
}