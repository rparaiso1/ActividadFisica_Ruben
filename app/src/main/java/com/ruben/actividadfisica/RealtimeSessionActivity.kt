package com.ruben.actividadfisica

import android.animation.ValueAnimator
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.abs

class RealtimeSessionActivity : AppCompatActivity(), SensorEventListener {

    companion object {
        const val EXTRA_NAME = "extra_name"
        const val EXTRA_DURATION = "extra_duration"
    }

    private lateinit var root: LinearLayout
    private lateinit var tvInfo: TextView
    private lateinit var tvMotion: TextView

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    // Última lectura para calcular cambios
    private var lastX = 0f
    private var lastY = 0f
    private var lastZ = 0f
    private var hasLast = false

    private var currentBgColor: Int = Color.parseColor("#E0E0E0")
    private var bgAnimator: ValueAnimator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_realtime_session)

        root = findViewById(R.id.rootRealtime)
        tvInfo = findViewById(R.id.tvInfo)
        tvMotion = findViewById(R.id.tvMotion)

        // FONDO INICIAL
        root.setBackgroundColor(currentBgColor)

        // extras
        val name = intent.getStringExtra(EXTRA_NAME) ?: "-"
        val duration = intent.getIntExtra(EXTRA_DURATION, -1)
        tvInfo.text = "Actividad: $name | Duración: $duration min"

        findViewById<Button>(R.id.btnFinish).setOnClickListener {
            Toast.makeText(this, "Sesión finalizada", Toast.LENGTH_SHORT).show()
            finish()
        }

        // Sensor
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (accelerometer == null) {
            tvMotion.text = "Acelerómetro no disponible"
            animateBackgroundColor(Color.LTGRAY)
        }
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
        bgAnimator?.cancel()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        // Primera lectura
        if (!hasLast) {
            lastX = x; lastY = y; lastZ = z
            hasLast = true
            return
        }

        // MMovimiento
        val delta = abs(x - lastX) + abs(y - lastY) + abs(z - lastZ)
        lastX = x; lastY = y; lastZ = z

        // Umbrales ajustables
        val (text, color) = when {
            delta < 0.8f -> "Sin movimiento" to Color.parseColor("#E0E0E0")
            delta < 3.0f -> "Movimiento suave" to Color.parseColor("#66BB6A")
            else -> "Movimiento intenso" to Color.parseColor("#E57373")
        }

        tvMotion.text = text
        animateBackgroundColor(color)
    }

    /**
     * Transición suaVE.
     */
    private fun animateBackgroundColor(toColor: Int) {
        if (toColor == currentBgColor) return

        bgAnimator?.cancel()
        bgAnimator = ValueAnimator.ofArgb(currentBgColor, toColor).apply {
            duration = 300
            addUpdateListener { animator ->
                val c = animator.animatedValue as Int
                root.setBackgroundColor(c)
            }
            start()
        }

        currentBgColor = toColor
    }
}
