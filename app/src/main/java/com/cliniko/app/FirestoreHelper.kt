package com.cliniko.app.firebase

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore

class FirestoreHelper {

    private val db = FirebaseFirestore.getInstance()

    // Register a new user
    fun registerUser(email: String, mobile: String, password: String, onResult: (Boolean) -> Unit) {
        val user = hashMapOf(
            "email" to email,
            "mobile" to mobile,
            "password" to password
        )

        db.collection("users")
            .add(user)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    // Check user login
    fun checkUser(email: String, password: String, onResult: (Boolean) -> Unit) {
        db.collection("users")
            .whereEqualTo("email", email)
            .whereEqualTo("password", password)
            .get()
            .addOnSuccessListener { result ->
                onResult(!result.isEmpty)
            }
            .addOnFailureListener {
                onResult(false)
            }
    }

    // Check if slot is already booked
    fun isSlotAlreadyBooked(date: String, time: String, callback: (Boolean) -> Unit) {
        val db = FirebaseFirestore.getInstance()
        db.collection("bookings")
            .whereEqualTo("date", date)
            .whereEqualTo("time", time)
            .get()
            .addOnSuccessListener { documents ->
                callback(!documents.isEmpty)
            }
            .addOnFailureListener {
                callback(false)
            }
    }


    // Insert a new booking
    fun insertBooking(
        name: String,
        age: Int,
        gender: String,
        mobile: String,
        testType: String,
        date: String,
        time: String,
        paymentMode: String,
        onResult: (Boolean) -> Unit
    ) {
        val booking = hashMapOf(
            "name" to name,
            "age" to age,
            "gender" to gender,
            "mobile" to mobile,
            "testType" to testType,
            "date" to date,
            "time" to time,
            "paymentMode" to paymentMode
        )

        db.collection("bookings")
            .add(booking)
            .addOnSuccessListener {
                Log.d("Firestore", "Booking added with ID: ${it.id}")
                onResult(true)
            }
            .addOnFailureListener {
                Log.e("Firestore", "Booking insert failed", it)
                onResult(false)
            }
    }

    // Get all bookings as formatted strings
    fun getAllBookings(onResult: (List<String>) -> Unit) {
        db.collection("bookings")
            .get()
            .addOnSuccessListener { result ->
                val bookings = result.map { doc ->
                    val name = doc.getString("name") ?: ""
                    val age = doc.getLong("age")?.toInt() ?: 0
                    val gender = doc.getString("gender") ?: ""
                    val mobile = doc.getString("mobile") ?: ""
                    val testType = doc.getString("testType") ?: ""
                    val date = doc.getString("date") ?: ""
                    val time = doc.getString("time") ?: ""
                    val payment = doc.getString("paymentMode") ?: ""

                    """
                    Name: $name
                    Age: $age
                    Gender: $gender
                    Mobile: $mobile
                    Test: $testType
                    Date: $date
                    Time: $time
                    Payment: $payment
                    """.trimIndent()
                }
                onResult(bookings)
            }
            .addOnFailureListener {
                onResult(emptyList())
            }
    }

    // Get total user count
    fun getUserCount(onResult: (Int) -> Unit) {
        db.collection("users")
            .get()
            .addOnSuccessListener { onResult(it.size()) }
            .addOnFailureListener { onResult(0) }
    }

    // Get total booking count
    fun getBookingCount(onResult: (Int) -> Unit) {
        db.collection("bookings")
            .get()
            .addOnSuccessListener { onResult(it.size()) }
            .addOnFailureListener { onResult(0) }
    }

    // Get booking document ID by position
    fun getBookingIdByPosition(position: Int, onResult: (String?) -> Unit) {
        db.collection("bookings")
            .get()
            .addOnSuccessListener { result ->
                val docId = result.documents.getOrNull(position)?.id
                onResult(docId)
            }
            .addOnFailureListener {
                onResult(null)
            }
    }

    // Delete booking by document ID
    fun deleteBookingById(docId: String, onResult: (Boolean) -> Unit) {
        db.collection("bookings").document(docId)
            .delete()
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }
}