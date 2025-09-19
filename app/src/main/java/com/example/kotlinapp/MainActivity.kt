package com.example.kotlinapp

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.*
import android.view.View
import android.view.animation.AnimationUtils
import android.graphics.drawable.GradientDrawable
import android.graphics.Color
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {
    
    private lateinit var profileLogo: ImageView
    private lateinit var nameDisplay: TextView
    private lateinit var backArrow: ImageView
    private lateinit var settingsIcon: ImageView
    private lateinit var favouritesLayout: LinearLayout
    private lateinit var languageLayout: LinearLayout
    private lateinit var locationLayout: LinearLayout
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        initializeViews()
        setupClickListeners()
        setupProfile()
        
        // Menampilkan toast selamat datang
        Toast.makeText(this, "Selamat datang di Profil Naufal Oktora Siswanto!", Toast.LENGTH_LONG).show()
    }
    
    private fun initializeViews() {
        profileLogo = findViewById(R.id.profileLogo)
        nameDisplay = findViewById(R.id.nameDisplay)
        backArrow = findViewById(R.id.backArrow)
        settingsIcon = findViewById(R.id.settingsIcon)
        favouritesLayout = findViewById(R.id.favouritesLayout)
        languageLayout = findViewById(R.id.languageLayout)
        locationLayout = findViewById(R.id.locationLayout)
    }
    
    private fun setupClickListeners() {
        profileLogo.setOnClickListener {
            showName()
        }
        
        backArrow.setOnClickListener {
            finish()
        }
        
        settingsIcon.setOnClickListener {
            showSettings()
        }
        
        favouritesLayout.setOnClickListener {
            showFavouritesPopup()
        }
        
        languageLayout.setOnClickListener {
            showLanguagePopup()
        }
        
        locationLayout.setOnClickListener {
            showLocationPopup()
        }
    }
    
    private fun setupProfile() {
        // Name is now always visible
    }
    
    private fun showName() {
        // Toast notification when profile logo is clicked
        Toast.makeText(this, "Halo! Saya Naufal Oktora Siswanto", Toast.LENGTH_SHORT).show()
    }
    
    private fun showSettings() {
        Toast.makeText(this, "Settings", Toast.LENGTH_SHORT).show()
    }
    
    private fun showFavouritesPopup() {
        val builder = android.app.AlertDialog.Builder(this)
        builder.setTitle("Favourites")
        builder.setMessage("Sunday Morning Riding")
        builder.setPositiveButton("OK") { dialog, _ ->
            dialog.dismiss()
        }
        builder.show()
    }
    
    private fun showLanguagePopup() {
        val builder = android.app.AlertDialog.Builder(this)
        builder.setTitle("Language")
        builder.setMessage("Bahasa Indonesia")
        builder.setPositiveButton("OK") { dialog, _ ->
            dialog.dismiss()
        }
        builder.show()
    }
    
    private fun showLocationPopup() {
        val builder = android.app.AlertDialog.Builder(this)
        builder.setTitle("Location")
        builder.setMessage("Malang")
        builder.setPositiveButton("OK") { dialog, _ ->
            dialog.dismiss()
        }
        builder.show()
    }
    
    private fun getCurrentTime(): String {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        return sdf.format(Date())
    }
    
    private fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
        return sdf.format(Date())
    }
}
