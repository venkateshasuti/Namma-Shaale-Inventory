package com.nammashaale.inventory

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.nammashaale.inventory.data.db.NammaShaalDatabase
import com.nammashaale.inventory.data.local.UserPreferences
import com.nammashaale.inventory.data.model.Asset
import com.nammashaale.inventory.data.repository.AssetRepository
import com.nammashaale.inventory.data.repository.AuthRepository
import com.nammashaale.inventory.worker.MonthlyHealthCheckWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class NammaShaalApplication : Application() {

    private val database by lazy { NammaShaalDatabase.getDatabase(this) }
    val repository by lazy { 
        AssetRepository(
            database.assetDao(),
            database.healthCheckDao(),
            database.issueLogDao(),
            database.repairRequestDao()
        )
    }
    private val userPreferences by lazy { UserPreferences(this) }
    val authRepository by lazy { AuthRepository(database.userDao(), userPreferences) }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        scheduleMonthlyHealthCheck()
        seedDataIfNeeded()
    }

    private fun seedDataIfNeeded() {
        CoroutineScope(Dispatchers.IO).launch {
            val count = repository.getAssetCount().first()
            if (count == 0) {
                val categories = listOf("Lab Equipment", "Sports Kit", "Technology", "Furniture", "Art & Craft")
                val assets = mutableListOf<Asset>()
                
                val itemNames = mapOf(
                    "Lab Equipment" to listOf("Microscope", "Beaker Set", "Bunsen Burner", "Test Tube Rack", "Digital Scale"),
                    "Sports Kit" to listOf("Football", "Cricket Bat", "Basketball", "Badminton Racket", "Volleyball"),
                    "Technology" to listOf("Laptop", "Tablet", "Projector", "Speaker", "Desktop PC"),
                    "Furniture" to listOf("Desk", "Chair", "Bookshelf", "Cupboard", "Whiteboard"),
                    "Art & Craft" to listOf("Easel", "Paint Set", "Clay Kit", "Canvas Board", "Sketchbook")
                )

                for (i in 1..50) {
                    val category = categories[(i - 1) % categories.size]
                    val possibleNames = itemNames[category] ?: listOf("General Item")
                    val name = "${possibleNames[(i / 5) % possibleNames.size]} #$i"
                    val serialNumber = "NS-${1000 + i}"
                    
                    assets.add(
                        Asset(
                            name = name,
                            category = category,
                            serialNumber = serialNumber,
                            status = if (i % 10 == 0) "broken" else if (i % 7 == 0) "repair" else "working"
                        )
                    )
                }
                repository.insertAssets(assets)
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Health Check Reminders"
            val descriptionText = "Notifications for monthly asset health checks"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel("health_check_reminders", name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun scheduleMonthlyHealthCheck() {
        val workRequest = PeriodicWorkRequestBuilder<MonthlyHealthCheckWorker>(
            30, TimeUnit.DAYS
        ).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "MonthlyHealthCheck",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}
