package com.example.clinics.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.clinics.data.Repository
import com.example.clinics.databinding.ActivityLoginBinding
import com.example.clinics.models.User
import java.util.UUID

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()

            if (email.isEmpty() && phone.isEmpty()) {
                Toast.makeText(this, "Enter email or phone", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // normalize email to nullable
            val emailOrNull = email.ifEmpty { null }

            // look up user directly from the repository list (defensive: works even if findUserByEmail is missing)
            var user = Repository.users.find { it.email == emailOrNull }

            if (user == null) {
                user = User(
                    id = UUID.randomUUID().toString(),
                    name = "Patient",
                    phone = phone,
                    email = emailOrNull
                )
                Repository.registerUser(user)
            }

            // pass userId to MainActivity (demo)
            val i = Intent(this, MainActivity::class.java)
            i.putExtra("userId", user.id)
            startActivity(i)
            finish()
        }

        binding.btnRegister.setOnClickListener {
            // Use string-based class name to avoid compile-time errors if RegisterActivity is in a different package.
            val intent = Intent()
            intent.setClassName(this, "com.example.clinics.ui.RegisterActivity")
            startActivity(intent)
        }
    }
}
