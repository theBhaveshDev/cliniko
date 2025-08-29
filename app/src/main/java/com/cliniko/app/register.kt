package com.cliniko.app

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class register : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        val emailEditText = findViewById<EditText>(R.id.e)
        val mobileEditText = findViewById<EditText>(R.id.n)
        val passwordEditText = findViewById<EditText>(R.id.p)
        val rePasswordEditText = findViewById<EditText>(R.id.pr)
        val registerButton = findViewById<Button>(R.id.re)

        // Password validator: at least 8 chars with a digit
        fun isSimplePassword(password: String): Boolean {
            val passwordRegex = Regex("^(?=.*\\d).{8,}$")
            return passwordRegex.matches(password)
        }

        registerButton.setOnClickListener {
            val email = emailEditText.text.toString().trim()
            val mobile = mobileEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()
            val rePassword = rePasswordEditText.text.toString().trim()

            // Validate email format
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailEditText.error = "Invalid email address"
                return@setOnClickListener
            }

            // Validate mobile number length and digits only
            if (mobile.length != 10 || !mobile.all { it.isDigit() }) {
                mobileEditText.error = "Enter valid 10-digit mobile number"
                return@setOnClickListener
            }

            // Validate password strength
            if (!isSimplePassword(password)) {
                passwordEditText.error = "Password must be at least 8 characters and contain a number"
                return@setOnClickListener
            }

            // Check password match
            if (password != rePassword) {
                rePasswordEditText.error = "Passwords do not match"
                return@setOnClickListener
            }

            // Check if email already registered
            auth.fetchSignInMethodsForEmail(email)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val signInMethods = task.result?.signInMethods
                        if (!signInMethods.isNullOrEmpty()) {
                            emailEditText.error = "Email is already registered"
                        } else {
                            // Create user in FirebaseAuth
                            auth.createUserWithEmailAndPassword(email, password)
                                .addOnSuccessListener { result ->
                                    val uid = result.user?.uid ?: return@addOnSuccessListener

                                    // Save user data in Firestore
                                    val userMap = hashMapOf(
                                        "email" to email,
                                        "mobile" to mobile,
                                        "role" to "patient",
                                        "password" to password,
                                        "approved" to false // Set to false if manual approval needed
                                    )

                                    firestore.collection("users")
                                        .document(uid)
                                        .set(userMap)
                                        .addOnSuccessListener {
                                            Toast.makeText(this, "Registration Successful", Toast.LENGTH_SHORT).show()

                                            // Sign out user after registration
                                            auth.signOut()

                                            // Navigate to login screen
                                            val intent = Intent(this, MainActivity::class.java)
                                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                            startActivity(intent)
                                            finish()
                                        }
                                        .addOnFailureListener {
                                            Toast.makeText(this, "Error saving user data", Toast.LENGTH_SHORT).show()
                                        }
                                }
                                .addOnFailureListener { exception ->
                                    Toast.makeText(this, "Registration Failed: ${exception.message}", Toast.LENGTH_LONG).show()
                                }
                        }
                    } else {
                        Toast.makeText(this, "Failed to check email: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                    }
                }
        }
    }
}
