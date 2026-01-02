package com.ruben.actividadfisica

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ruben.actividadfisica.model.ActivitySession
import com.ruben.actividadfisica.ui.ActivitySessionAdapter

class MainActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etDuration: EditText
    private lateinit var rvSessions: RecyclerView
    private lateinit var adapter: ActivitySessionAdapter

    // Lista en memoria
    private val sessions = mutableListOf<ActivitySession>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Referencias a la UI
        etName = findViewById(R.id.etName)
        etDuration = findViewById(R.id.etDuration)
        rvSessions = findViewById(R.id.rvSessions)

        // RecyclerView
        adapter = ActivitySessionAdapter()
        rvSessions.layoutManager = LinearLayoutManager(this)
        rvSessions.adapter = adapter
        adapter.submitList(sessions.toList())

        // Botón Guardar
        findViewById<Button>(R.id.btnSave).setOnClickListener {
            saveActivity()
        }

        // Botón Sesión en tiempo real
        findViewById<Button>(R.id.btnStartRealtime).setOnClickListener {
            startRealtime()
        }
    }

    /**
     * VAlidar entradas, crear ActivitySession y añadir al RecyclerView
     */
    private fun saveActivity() {
        val nameRaw = etName.text.toString().trim()
        val durationRaw = etDuration.text.toString().trim()

        // Validación texto
        if (nameRaw.isEmpty()) {
            Toast.makeText(this, "Escribe el nombre de la actividad", Toast.LENGTH_SHORT).show()
            return
        }

        // Validación número
        val duration = durationRaw.toIntOrNull()
        if (duration == null || duration <= 0) {
            Toast.makeText(this, "Duración inválida (usa un número > 0)", Toast.LENGTH_SHORT).show()
            return
        }

        // Crear sesión con fecha/hora actual
        val session = ActivitySession(
            name = nameRaw,
            durationMinutes = duration,
            timestampMillis = System.currentTimeMillis(),
            type = inferTypeFromName(nameRaw)
        )

        // Insertar arriba (más reciente primero)
        sessions.add(0, session)

        //  una nueva lista (submit)
        adapter.submitList(sessions.toList())

        Toast.makeText(this, "Actividad guardada", Toast.LENGTH_SHORT).show()

        // Limpiar campos
        etName.text.clear()
        etDuration.text.clear()
    }

    /**
     * Abrir la segunda pantalla pasando nombre y duración
     */
    private fun startRealtime() {
        val nameRaw = etName.text.toString().trim()
        val durationRaw = etDuration.text.toString().trim()

        if (nameRaw.isEmpty()) {
            Toast.makeText(this, "Escribe el nombre antes de iniciar", Toast.LENGTH_SHORT).show()
            return
        }

        val duration = durationRaw.toIntOrNull()
        if (duration == null || duration <= 0) {
            Toast.makeText(this, "Duración inválida antes de iniciar", Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(this, RealtimeSessionActivity::class.java).apply {
            putExtra(RealtimeSessionActivity.EXTRA_NAME, nameRaw)
            putExtra(RealtimeSessionActivity.EXTRA_DURATION, duration)
        }
        startActivity(intent)
    }

    /**
     * Clasificación simple de tipo de actividad según el nombre*/
    private fun inferTypeFromName(name: String): String {
        val n = name.lowercase()
        return when {
            "correr" in n || "running" in n -> "Cardio"
            "caminar" in n || "andar" in n -> "Cardio"
            "yoga" in n -> "Flexibilidad"
            "gimnasio" in n || "pesas" in n -> "Fuerza"
            else -> "General"
        }
    }
}
