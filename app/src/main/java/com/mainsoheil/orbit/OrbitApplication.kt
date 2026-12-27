package com.mainsoheil.orbit

import android.app.Application
import androidx.room.Room
import com.mainsoheil.orbit.data.OrbitDatabase
import com.mainsoheil.orbit.data.OrbitRepository
import com.mainsoheil.orbit.notifications.NotificationHelper

/**
 * Manual dependency container. Orbit is small enough that a DI framework
 * would add more complexity than it removes; everything is created here
 * and handed to ViewModels through factories.
 */
class OrbitApplication : Application() {
    lateinit var repository: OrbitRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val database = Room.databaseBuilder(
            applicationContext,
            OrbitDatabase::class.java,
            "orbit.db",
        ).build()
        repository = OrbitRepository(applicationContext, database)
        NotificationHelper.ensureChannel(applicationContext)
    }
}
