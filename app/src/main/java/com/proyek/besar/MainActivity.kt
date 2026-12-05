package com.proyek.besar

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val txtJudul = findViewById<TextView>(R.id.txtJudul)
        val btnAksi = findViewById<Button>(R.id.btnAksi)

        var hitung = 0
        btnAksi.setOnClickListener {
            hitung++
            txtJudul.text = "Diklik $hitung kali"
        }
    }
}
