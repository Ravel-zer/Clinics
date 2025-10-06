// app/src/main/java/com/example/clinics/LoginActivity.kt
package com.example.clinics

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.clinics.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            performLogin()
        }

        binding.tvRegister.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }

    private fun performLogin() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (TextUtils.isEmpty(email)) {
            binding.etEmail.error = "Email is required"
            binding.etEmail.requestFocus()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = "Enter a valid email address"
            binding.etEmail.requestFocus()
            return
        }

        if (TextUtils.isEmpty(password)) {
            binding.etPassword.error = "Password is required"
            binding.etPassword.requestFocus()
            return
        }

        // Simulate login (replace with actual authentication logic)
        if (email == "test@example.com" && password == "password123") {
            Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show()
            // In a real app, you would save user session (e.g., SharedPreferences)
            // and then navigate to MainActivity
            val intent = Intent(this, MainActivity::class.java)
            // Set a flag or pass data to indicate successful login
            // A better way is to use SharedPreferences or a ViewModel
            startActivity(intent)
            finish() // Close LoginActivity
        } else {
            Toast.makeText(this, "Invalid Credentials", Toast.LENGTH_SHORT).show()
        }
    }
}
