package com.jowjarvis.autonomous

import android.app.Activity
import android.os.Bundle
import android.widget.*
import android.graphics.Color
import android.view.Gravity
import android.content.Intent
import android.os.Build
import java.util.*

class MainActivity : Activity() {
    private lateinit var statusText: TextView
    private lateinit var levelText: TextView
    private lateinit var wealthText: TextView
    private lateinit var logText: TextView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0a0a0a"))
            setPadding(40, 60, 40, 40)
        }
        
        // Título
        val title = TextView(this).apply {
            text = "🤖 JOWJARVIS AI"
            textSize = 32f
            setTextColor(Color.parseColor("#00ff41"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 40)
        }
        layout.addView(title)
        
        // Status Card
        val statusCard = createCard("STATUS DO SISTEMA")
        statusText = TextView(this).apply {
            text = "🟢 OPERACIONAL\n⚡ Todos os módulos ativos\n🔋 Modo autônomo ativado"
            textSize = 16f
            setTextColor(Color.parseColor("#00ff41"))
            setPadding(20, 20, 20, 20)
        }
        statusCard.addView(statusText)
        layout.addView(statusCard)
        
        // Level Card
        val levelCard = createCard("EVOLUÇÃO")
        levelText = TextView(this).apply {
            text = "📊 Nível: 1\n⭐ Experiência: 0 XP"
            textSize = 16f
            setTextColor(Color.parseColor("#00d4ff"))
            setPadding(20, 20, 20, 20)
        }
        levelCard.addView(levelText)
        layout.addView(levelCard)
        
        // Wealth Card
        val wealthCard = createCard("MOTOR DE RIQUEZA")
        wealthText = TextView(this).apply {
            text = "💰 Oportunidades detectadas: 0\n📈 Análises em curso..."
            textSize = 16f
            setTextColor(Color.parseColor("#ffd700"))
            setPadding(20, 20, 20, 20)
        }
        wealthCard.addView(wealthText)
        layout.addView(wealthCard)
        
        // Log Card
        val logCard = createCard("LOG DO SISTEMA")
        logText = TextView(this).apply {
            text = "🔄 Sistema iniciando...\n✅ IA Core carregado\n✅ Serviços autônomos ativos"
            textSize = 14f
            setTextColor(Color.parseColor("#888888"))
            setPadding(20, 20, 20, 20)
            maxLines = 10
        }
        logCard.addView(logText)
        layout.addView(logCard)
        
        setContentView(layout)
        
        // Iniciar serviço autônomo
        val serviceIntent = Intent(this, AutonomousService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
        
        // Atualizar UI a cada 3 segundos
        Timer().scheduleAtFixedRate(object : TimerTask() {
            override fun run() {
                runOnUiThread { updateUI() }
            }
        }, 0, 3000)
    }
    
    private fun createCard(title: String): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1a1a1a"))
            setPadding(30, 30, 30, 30)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 0, 0, 30)
            layoutParams = params
            
            val titleView = TextView(context).apply {
                text = title
                textSize = 18f
                setTextColor(Color.parseColor("#ffffff"))
                setPadding(0, 0, 0, 20)
            }
            addView(titleView)
        }
    }
    
    private fun updateUI() {
        val prefs = getSharedPreferences("jowjarvis", MODE_PRIVATE)
        val level = prefs.getInt("level", 1)
        val xp = prefs.getInt("xp", 0)
        val wealth = prefs.getInt("wealth_opportunities", 0)
        val lastLog = prefs.getString("last_log", "Sistema ativo")
        
        levelText.text = "📊 Nível: $level\n⭐ Experiência: $xp XP"
        wealthText.text = "💰 Oportunidades: $wealth\n📈 Motor ativo 24/7"
        
        val timestamp = java.text.SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        logText.text = "[$timestamp] $lastLog\n" + logText.text.split("\n").take(9).joinToString("\n")
    }
}
