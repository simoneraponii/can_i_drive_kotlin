package com.raponisoftware.canidrive.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.raponisoftware.canidrive.data.db.dao.*
import com.raponisoftware.canidrive.data.db.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.raponisoftware.canidrive.data.db.Converters

@Database(
    entities = [
        Utente::class,
        Bevanda::class,
        Sessione::class,
        SessioneBevanda::class,
        TestStabilita::class,
        TestReazione::class,
        TestBersagli::class,
        TestPercorso::class,
        TestCamminata::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun utenteDao(): UtenteDao
    abstract fun bevandaDao(): BevandaDao
    abstract fun sessioneDao(): SessioneDao
    abstract fun sessioneBevandaDao(): SessioneBevandaDao
    abstract fun testStabilitaDao(): TestStabilitaDao
    abstract fun testReazioneDao(): TestReazioneDao
    abstract fun testBersagliDao(): TestBersagliDao
    abstract fun testPercorsoDao(): TestPercorsoDao
    abstract fun testCamminataDao(): TestCamminataDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE utenti ADD COLUMN email TEXT NOT NULL DEFAULT ''")
                database.execSQL("ALTER TABLE utenti ADD COLUMN passwordHash TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "canidrive.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                INSTANCE?.bevandaDao()?.inserisciTutte(bevandePredefinite())
                            }
                        }
                    })
                    .build()
                    .also { INSTANCE = it }
            }

        private fun bevandePredefinite() = listOf(
            Bevanda(nome = "Birra (media)",     gradazioneAlcolica = 5.0,  volumeStandardMl = 330),
            Bevanda(nome = "Birra (piccola)",   gradazioneAlcolica = 5.0,  volumeStandardMl = 200),
            Bevanda(nome = "Vino rosso",        gradazioneAlcolica = 13.0, volumeStandardMl = 125),
            Bevanda(nome = "Vino bianco",       gradazioneAlcolica = 11.0, volumeStandardMl = 125),
            Bevanda(nome = "Prosecco",          gradazioneAlcolica = 11.0, volumeStandardMl = 100),
            Bevanda(nome = "Whiskey",           gradazioneAlcolica = 40.0, volumeStandardMl = 40),
            Bevanda(nome = "Vodka",             gradazioneAlcolica = 40.0, volumeStandardMl = 40),
            Bevanda(nome = "Rum",               gradazioneAlcolica = 40.0, volumeStandardMl = 40),
            Bevanda(nome = "Gin",               gradazioneAlcolica = 40.0, volumeStandardMl = 40),
            Bevanda(nome = "Tequila",           gradazioneAlcolica = 38.0, volumeStandardMl = 40),
            Bevanda(nome = "Amaro",             gradazioneAlcolica = 30.0, volumeStandardMl = 40),
            Bevanda(nome = "Grappa",            gradazioneAlcolica = 42.0, volumeStandardMl = 40),
            Bevanda(nome = "Aperol Spritz",     gradazioneAlcolica = 11.0, volumeStandardMl = 200),
            Bevanda(nome = "Campari Soda",      gradazioneAlcolica = 10.0, volumeStandardMl = 150),
            Bevanda(nome = "Negroni",           gradazioneAlcolica = 25.0, volumeStandardMl = 100),
            Bevanda(nome = "Mojito",            gradazioneAlcolica = 10.0, volumeStandardMl = 250),
            Bevanda(nome = "Black Russian",     gradazioneAlcolica = 20.0, volumeStandardMl = 150),
            Bevanda(nome = "Tequila Boom Boom", gradazioneAlcolica = 15.0, volumeStandardMl = 150),
            Bevanda(nome = "Limoncello",        gradazioneAlcolica = 30.0, volumeStandardMl = 50),
            Bevanda(nome = "Sambuca",           gradazioneAlcolica = 38.0, volumeStandardMl = 40)
        )
    }
}