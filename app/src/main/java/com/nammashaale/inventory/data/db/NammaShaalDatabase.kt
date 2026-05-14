package com.nammashaale.inventory.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.nammashaale.inventory.data.db.dao.*
import com.nammashaale.inventory.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Asset::class, HealthCheckRecord::class, IssueLog::class, RepairRequest::class, User::class],
    version = 3,
    exportSchema = false
)
abstract class NammaShaalDatabase : RoomDatabase() {

    abstract fun assetDao(): AssetDao
    abstract fun healthCheckDao(): HealthCheckDao
    abstract fun issueLogDao(): IssueLogDao
    abstract fun repairRequestDao(): RepairRequestDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: NammaShaalDatabase? = null

        fun getDatabase(context: Context): NammaShaalDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NammaShaalDatabase::class.java,
                    "namma_shaale_db"
                )
                .fallbackToDestructiveMigration()
                .addCallback(DatabaseCallback(context))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    prepopulateDatabase(database.assetDao())
                }
            }
        }

        suspend fun prepopulateDatabase(assetDao: AssetDao) {
            val sampleAssets = listOf(
                Asset(name = "Compound Microscope", category = "Lab Equipment", serialNumber = "KRL-MIC-001", status = "working"),
                Asset(name = "Football (Match Set)", category = "Sports Kit", serialNumber = "KRL-SPT-005", status = "broken"),
                Asset(name = "Student Tablets (10)", category = "Technology", serialNumber = "KRL-TAB-012", status = "repair"),
                Asset(name = "Human Skeleton Model", category = "Lab Equipment", serialNumber = "KRL-MIC-003", status = "working"),
                Asset(name = "Volleyball Net", category = "Sports Kit", serialNumber = "KRL-SPT-009", status = "repair"),
                Asset(name = "Epson Projector", category = "Technology", serialNumber = "KRL-PROJ-001", status = "working"),
                Asset(name = "Chemistry Reagent Set", category = "Lab Equipment", serialNumber = "KRL-CHEM-002", status = "broken"),
                Asset(name = "Badminton Rackets (4)", category = "Sports Kit", serialNumber = "KRL-SPT-014", status = "working"),
                Asset(name = "Colour Printer", category = "Technology", serialNumber = "KRL-PRN-003", status = "repair"),
                Asset(name = "Art Supply Kit", category = "Art & Craft", serialNumber = "KRL-ART-001", status = "working")
            )
            sampleAssets.forEach { assetDao.insertAsset(it) }
        }
    }
}
