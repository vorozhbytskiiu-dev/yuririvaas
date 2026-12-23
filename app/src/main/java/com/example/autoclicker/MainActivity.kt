package com.example.autoclicker

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var intervalInput: EditText
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        intervalInput = findViewById(R.id.interval_input)
        statusText = findViewById(R.id.status_text)
        intervalInput.setText(AppPrefs.getIntervalMs(this).toString())

        findViewById<Button>(R.id.btn_accessibility).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        findViewById<Button>(R.id.btn_overlay_permission).setOnClickListener {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        }

        findViewById<Button>(R.id.btn_save_interval).setOnClickListener {
            val ms = intervalInput.text.toString().toLongOrNull()
            if (ms == null || ms < 50) {
                Toast.makeText(this, "Мінімум 50 мс", Toast.LENGTH_SHORT).show()
            } else {
                AppPrefs.setIntervalMs(this, ms)
                Toast.makeText(this, "Збережено", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btn_start_overlay).setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Спочатку дай дозвіл \"поверх інших застосунків\"", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            startService(Intent(this, OverlayService::class.java))
            Toast.makeText(this, "Плаваюча кнопка запущена", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btn_stop_overlay).setOnClickListener {
            stopService(Intent(this, OverlayService::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        val serviceOn = ClickAccessibilityService.instance != null
        statusText.text = if (serviceOn)
            "Accessibility-сервіс: увімкнено"
        else
            "Accessibility-сервіс: вимкнено (натисни кнопку вище)"
    }
}
