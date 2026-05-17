package com.example.studysprint.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.studysprint.data.Prefs
import com.example.studysprint.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(com.example.studysprint.R.string.settings_title)
        val currentMinutes = Prefs.getSprintMinutes(this)
        binding.etMinutes.setText(currentMinutes.toString())

        binding.btnSaveSettings.setOnClickListener {
            val minutes = binding.etMinutes.text.toString().toIntOrNull()
            if (minutes == null || minutes <= 0 || minutes > 180) {
                Toast.makeText(this, "Enter minutes between 1 and 180.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            Prefs.setSprintMinutes(this, minutes)
            Toast.makeText(this, "Saved: $minutes minutes", Toast.LENGTH_SHORT).show()
            finish()
        }


    }
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true}
}