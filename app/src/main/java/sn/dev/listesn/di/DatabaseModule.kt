package sn.dev.listesn.di


import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import sn.dev.listesn.data.local.UserDao
import sn.dev.listesn.data.local.UserDatabase
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): UserDatabase =
        Room.databaseBuilder(ctx, UserDatabase::class.java, "listesn.db").build()

    @Provides
    fun provideUserDao(db: UserDatabase): UserDao = db.userDao()
}