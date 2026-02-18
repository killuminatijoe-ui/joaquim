package com.jowjarvis.autonomous

import android.app.*
import android.content.Intent
import android.os.IBinder
import android.os.Build
import androidx.core.app.NotificationCompat
import java.util.*

class AutonomousService : Service() {
    private lateinit var aiCore: AICore
    private lateinit var timer: Timer
    
    override fun onCreate() {
        super.onCreate()
        aiCore = AICore(this)
        
        createNotificationChannel()
        startForeground(1, createNotification("Sistema Autônomo Ativo"))
        
        timer = Timer()
        timer.scheduleAtFixedRate(object : TimerTask() {
            override fun run() {
                executeAutonomousCycle()
            }
        }, 0, 60000)
    }
    
    private fun executeAutonomousCycle() {
        try {
            val evolveResult = aiCore.evolve()
            Thread.sleep(500)
            
            val wealthResult = aiCore.analyzeWealth()
            Thread.sleep(500)
            
            val securityResult = aiCore.scanThreats()
            Thread.sleep(500)
            
            val sensorsResult = aiCore.updateSensors()
            
            if (evolveResult.startsWith("LEVEL_UP")) {
                val level = evolveResult.split(":")[1]
                showNotification("🎉 Level Up!", "JowJarvis atingiu nível $level!")
            }
            
            val status = aiCore.getStatus()
            updateNotification("Lvl ${status["level"]} | ${status["xp"]} XP | ${status["wealth"]} oportunidades")
            
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "jowjarvis_service",
                "JowJarvis Autônomo",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Sistema IA autônomo em execução"
            }
            
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
    
    private fun createNotification(text: String): Notification {
        return NotificationCompat.Builder(this, "jowjarvis_service")
            .setContentTitle("🤖 JowJarvis AI")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }
    
    private fun updateNotification(text: String) {
        val notification = createNotification(text)
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(1, notification)
    }
    
    private fun showNotification(title: String, message: String) {
        val notification = NotificationCompat.Builder(this, "jowjarvis_service")
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    override fun onDestroy() {
        timer.cancel()
        super.onDestroy()
    }
}
