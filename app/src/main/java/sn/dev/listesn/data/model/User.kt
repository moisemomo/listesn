package sn.dev.listesn.data.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: Int,
    val firstname: String,
    val lastname: String,
    val email: String,
    val phone: String,
    val website: String,
    @Embedded val address: Address,
    @Embedded(prefix = "company_") val company: Company,
)

@Serializable
data class Address(
    val street: String,
    val suite: String,
    val city: String,
    val zipcode: String,
)

@Serializable
data class Company(
    val name: String,
    val catchPhrase: String,
)


