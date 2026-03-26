package sn.dev.listesn.data.remote


import retrofit2.http.GET
import retrofit2.http.Path
import sn.dev.listesn.data.model.User

interface UsersApi {

    @GET("users")
    suspend fun getUsers(): List<User>

    @GET("users/{id}")
    suspend fun getUserById(@Path("id") id: Int): User
}