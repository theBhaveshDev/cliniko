package com.cliniko.app

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        // Auto-login if already authenticated
        val currentUser = auth.currentUser
        if (currentUser != null) {
            checkUserRole(currentUser.uid)
            return
        }

        val emailEditText = findViewById<EditText>(R.id.le)
        val passwordEditText = findViewById<EditText>(R.id.pss)
        val loginButton = findViewById<Button>(R.id.log)
        val signupButton = findViewById<TextView>(R.id.sign)

        loginButton.setOnClickListener {
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener { result ->
                    val uid = result.user?.uid ?: return@addOnSuccessListener
                    checkUserRole(uid)
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show()
                }
        }

        signupButton.setOnClickListener {
            val intent = Intent(this, register::class.java)
            startActivity(intent)
        }
    }

    private fun checkUserRole(uid: String) {
        firestore.collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                val role = document.getString("role")
                val approved = document.getBoolean("approved") ?: false

                when {
                    role == "doctor" && approved -> {
                        navigateTo(Admin::class.java)
                    }
                    role == "patient" -> {
                        navigateTo(appointment::class.java)
                    }
                    else -> {
                        Toast.makeText(this, "Access denied. Not approved.", Toast.LENGTH_LONG).show()
                        auth.signOut()
                    }
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to fetch user role", Toast.LENGTH_SHORT).show()
            }
    }

    private fun navigateTo(destination: Class<*>) {
        val intent = Intent(this, destination)
        // Clear login from back stack
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
