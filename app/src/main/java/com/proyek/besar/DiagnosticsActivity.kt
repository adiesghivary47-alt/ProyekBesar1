package com.proyek.besar

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.View
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.proyek.besar.data.AlertPreferences
import com.proyek.besar.databinding.ActivityDiagnosticsBinding
import java.util.Locale

class DiagnosticsActivity : AppCompatActivity(), SensorEventListener {
    private lateinit var binding: ActivityDiagnosticsBinding
    private lateinit var prefs: AlertPreferences
    private lateinit var sensorManager: SensorManager
    private var lightSensor: Sensor? = null
    private var accelSensor: Sensor? = null
    private var luxText = "N/A"
    private var accelText = "N/A"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDiagnosticsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        prefs = AlertPreferences(this)
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
        accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val initRam = prefs.getRamThreshold()
        val initTemp = prefs.getTempThreshold()
        binding.seekRam.progress = (initRam - 50).coerceIn(0, 45)
        binding.seekTemp.progress = (initTemp - 35).coerceIn(0, 15)
        binding.txtRamSliderLabel.text = "Batas RAM: $initRam%"
        binding.txtTempSliderLabel.text = "Batas Suhu: $initTemp °C"

        binding.seekRam.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                binding.txtRamSliderLabel.text = "Batas RAM: ${p + 50}%"
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        binding.seekTemp.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                binding.txtTempSliderLabel.text = "Batas Suhu: ${p + 35} °C"
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        binding.btnSimpanPengaturan.setOnClickListener {
            prefs.setRamThreshold(binding.seekRam.progress + 50)
            prefs.setTempThreshold(binding.seekTemp.progress + 35)
            Toast.makeText(this, "Pengaturan disimpan", Toast.LENGTH_SHORT).show()
        }

        binding.btnTesGetar.setOnClickListener { testVibration() }
        binding.btnTesLayar.setOnClickListener { showScreenColorTest() }
    }

    override fun onResume() {
        super.onResume()
        lightSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
        accelSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_LIGHT -> luxText = String.format(Locale.US, "%.1f lx", event.values[0])
            Sensor.TYPE_ACCELEROMETER -> accelText = String.format(
                Locale.US, "X=%.2f Y=%.2f Z=%.2f", event.values[0], event.values[1], event.values[2]
            )
        }
        binding.txtSensorLive.text = "Sensor Cahaya: $luxText\nAkselerometer: $accelText"
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun testVibration() {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(400L, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(400L)
        }
    }

    private fun showScreenColorTest() {
        val colors = intArrayOf(Color.RED, Color.GREEN, Color.BLUE, Color.WHITE, Color.BLACK)
        var idx = 0
        val dialog = Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        val view = View(this).apply { setBackgroundColor(colors[0]) }
        view.setOnClickListener {
            idx++
            if (idx >= colors.size) dialog.dismiss() else view.setBackgroundColor(colors[idx])
        }
        dialog.setContentView(view)
        dialog.show()
    }
}
