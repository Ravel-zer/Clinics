// app/src/main/java/com/example/clinics/MainActivity.kt
package com.example.clinics

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.Navigation
import androidx.navigation.ui.NavigationUI
import com.example.clinics.databinding.ActivityMainBinding
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var isLoggedIn = false // Simulate login state

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check login status (for demonstration, assume not logged in initially)
        // In a real app, you would check SharedPreferences or a backend token
        if (!isLoggedIn) {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish() // Close MainActivity so user can't go back without logging in
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navView: BottomNavigationView = findViewById(R.id.bottomNav)
        val navController: NavController = Navigation.findNavController(this, R.id.nav_host_fragment)
        NavigationUI.setupWithNavController(navView, navController)

        // Example button click listener (if btnAmbilAntrian is still in main_activity)
        // If btnAmbilAntrian is moved to HomeFragment, this can be removed.
        val btnAmbilAntrian: Button? = findViewById(R.id.btnAmbilAntrian)
        btnAmbilAntrian?.setOnClickListener {
            Toast.makeText(this, "Ambil Antrian clicked from MainActivity", Toast.LENGTH_SHORT).show()
            // This button should ideally be handled within HomeFragment
        }
    }

    // Method to update login status (called from LoginActivity after successful login)
    fun setLoggedIn(loggedIn: Boolean) {
        this.isLoggedIn = loggedIn
    }
}
