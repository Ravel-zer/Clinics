package com.example.clinics.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.clinics.data.Repository
import com.example.clinics.databinding.ActivityRegisterBinding
import com.example.clinics.models.User
import java.util.UUID

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val emailRaw = binding.etEmail.text.toString().trim()

            if (name.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "Enter name and phone", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val email = emailRaw.ifEmpty { null }
            val u = User(id = UUID.randomUUID().toString(), name = name, phone = phone, email = email)
            Repository.registerUser(u)

            Toast.makeText(this, "Registered", Toast.LENGTH_SHORT).show()
            val i = Intent(this, MainActivity::class.java)
            i.putExtra("userId", u.id)
            startActivity(i)
            finish()
        }
    }
}
