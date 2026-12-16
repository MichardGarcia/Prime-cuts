package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SystemConfigEntity::class,
        ServiceEntity::class,
        AppointmentEntity::class,
        AgendaBlockEntity::class,
        TestimonialEntity::class,
        GalleryItemEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class PrimeCutsDatabase : RoomDatabase() {
    abstract fun barberDao(): BarberDao

    companion object {
        @Volatile
        private var INSTANCE: PrimeCutsDatabase? = null

        fun getInstance(context: Context): PrimeCutsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PrimeCutsDatabase::class.java,
                    "prime_cuts_barber.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
