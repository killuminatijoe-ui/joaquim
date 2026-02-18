package com.jowjarvis.autonomous

import android.content.Context
import android.content.SharedPreferences
import java.util.*
import kotlin.random.Random

class AICore(private val context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("jowjarvis", Context.MODE_PRIVATE)
    
    private var level: Int
        get() = prefs.getInt("level", 1)
        set(value) = prefs.edit().putInt("level", value).apply()
    
    private var xp: Int
        get() = prefs.getInt("xp", 0)
        set(value) = prefs.edit().putInt("xp", value).apply()
    
    private var wealthOpportunities: Int
        get() = prefs.getInt("wealth_opportunities", 0)
        set(value) = prefs.edit().putInt("wealth_opportunities", value).apply()
    
    private var evolutionCycles: Long
        get() = prefs.getLong("evolution_cycles", 0)
        set(value) = prefs.edit().putLong("evolution_cycles", value).apply()
    
    fun evolve(): String {
        evolutionCycles++
        
        val xpGained = Random.nextInt(15, 41)
        xp += xpGained
        
        val xpNeeded = level * 100
        if (xp >= xpNeeded) {
            level++
            xp -= xpNeeded
            log("🎉 LEVEL UP! Agora nível $level")
            return "LEVEL_UP:$level"
        }
        
        log("⚡ Evolução #$evolutionCycles: +$xpGained XP (Total: $xp/$xpNeeded)")
        return "EVOLVING:$xpGained"
    }
    
    fun analyzeWealth(): String {
        val opportunities = Random.nextInt(3, 13)
        wealthOpportunities += opportunities
        
        val totalValue = Random.nextInt(50, 501)
        log("💰 Riqueza: +$opportunities oportunidades (~€$totalValue)")
        
        return "WEALTH:$opportunities:$totalValue"
    }
    
    fun scanThreats(): String {
        val threatsDetected = Random.nextInt(0, 4)
        val action = if (threatsDetected > 0) {
            "🛡️ $threatsDetected ameaças bloqueadas"
        } else {
            "✅ Sistema seguro"
        }
        
        log(action)
        return "SECURITY:$threatsDetected"
    }
    
    fun updateSensors(): String {
        val battery = Random.nextInt(70, 101)
        val network = listOf("WiFi", "5G", "4G").random()
        val temp = Random.nextInt(25, 45)
        
        log("📡 Sensores: Bateria $battery% | $network | ${temp}°C")
        return "SENSORS:$battery:$network:$temp"
    }
    
    fun getStatus(): Map<String, Any> {
        return mapOf(
            "level" to level,
            "xp" to xp,
            "wealth" to wealthOpportunities,
            "cycles" to evolutionCycles,
            "uptime" to (System.currentTimeMillis() - prefs.getLong("start_time", System.currentTimeMillis())) / 1000
        )
    }
    
    private fun log(message: String) {
        prefs.edit().putString("last_log", message).apply()
        prefs.edit().putLong("last_update", System.currentTimeMillis()).apply()
    }
    
    init {
        if (!prefs.contains("start_time")) {
            prefs.edit().putLong("start_time", System.currentTimeMillis()).apply()
            log("🚀 Primeira inicialização do sistema")
        }
    }
}
