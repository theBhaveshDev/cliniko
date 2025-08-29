package com.cliniko.app

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.cliniko.app.firebase.FirestoreHelper
import java.util.*

class day : AppCompatActivity() {

    private val firestoreHelper = FirestoreHelper()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_day)

        val category = intent.getStringExtra("category") ?: "Unknown"

        val headerText = findViewById<TextView>(R.id.dayPageHeader)
        headerText.text = "Selected Category: $category"

        val tvDate = findViewById<TextView>(R.id.d)
        val tvTime = findViewById<TextView>(R.id.t)
        val rbOnline = findViewById<RadioButton>(R.id.rbOnline)
        val rbClinic = findViewById<RadioButton>(R.id.rbClinic)
        val cbConfirm = findViewById<CheckBox>(R.id.cbConfirm)
        val bookBtn = findViewById<Button>(R.id.bookBtn)

        val nameInput = findViewById<EditText>(R.id.etName)
        val ageInput = findViewById<EditText>(R.id.etAge)
        val mobileInput = findViewById<EditText>(R.id.etMobile)
        val genderSpinner = findViewById<Spinner>(R.id.spinnerGender)

        // Setup gender spinner
        val genderOptions = listOf("Male", "Female", "Other")
        val genderAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, genderOptions)
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        genderSpinner.adapter = genderAdapter

        var selectedDate = ""
        var selectedTime = ""

        // Date picker
        tvDate.setOnClickListener {
            val c = Calendar.getInstance()
            val datePicker = DatePickerDialog(this, { _, year, month, day ->
                selectedDate = "$day/${month + 1}/$year"
                tvDate.text = selectedDate
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
            datePicker.datePicker.minDate = c.timeInMillis
            datePicker.show()
        }

        // Time picker
        tvTime.setOnClickListener {
            val c = Calendar.getInstance()
            val timePicker = TimePickerDialog(this, { _, hour, minute ->
                selectedTime = String.format("%02d:%02d", hour, minute)
                tvTime.text = selectedTime
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true)
            timePicker.show()
        }

        // Booking logic
        bookBtn.setOnClickListener {
            val name = nameInput.text.toString().trim()
            val age = ageInput.text.toString().trim().toIntOrNull() ?: -1
            val gender = genderSpinner.selectedItem.toString()
            val mobile = mobileInput.text.toString().trim()
            val testType = category
            val paymentMode = when {
                rbOnline.isChecked -> "Online"
                rbClinic.isChecked -> "Clinic"
                else -> ""
            }

            // Validation
            when {
                name.isBlank() || age == -1 || gender.isBlank() || mobile.isBlank() -> {
                    Toast.makeText(this, "Please fill all patient details.", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                !mobile.matches(Regex("^\\d{10}$")) -> {
                    Toast.makeText(this, "Enter a valid 10-digit mobile number.", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                selectedDate.isBlank() || selectedTime.isBlank() -> {
                    Toast.makeText(this, "Please select both date and time.", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                paymentMode.isBlank() -> {
                    Toast.makeText(this, "Please select payment method.", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                !cbConfirm.isChecked -> {
                    Toast.makeText(this, "Please confirm appointment details.", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                else -> {
                    // Check for duplicate booking
                    firestoreHelper.isSlotAlreadyBooked( selectedDate, selectedTime) { alreadyBooked ->
                        if (alreadyBooked) {
                            Toast.makeText(this, "An appointment already exists for the selected date and time", Toast.LENGTH_LONG).show()
                        } else {
                            firestoreHelper.insertBooking(
                                name, age, gender, mobile, testType,
                                selectedDate, selectedTime, paymentMode
                            ) { success ->
                                if (success) {
                                    Toast.makeText(this, "Booking Confirmed!", Toast.LENGTH_SHORT).show()
                                    startActivity(Intent(this, done::class.java))
                                } else {
                                    Toast.makeText(this, "Booking Failed. Try again.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}