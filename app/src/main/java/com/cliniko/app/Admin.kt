package com.cliniko.app

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.widget.Toolbar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cliniko.app.firebase.FirestoreHelper


class Admin : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var statsText: TextView
    private lateinit var adapter: list
    private lateinit var bookings: MutableList<String>
    private val firestoreHelper = FirestoreHelper()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)
        val toolbar = findViewById<Toolbar>(R.id.topToolbar)
        setSupportActionBar(toolbar)

        recyclerView = findViewById(R.id.recyclerBookings)
        statsText = findViewById(R.id.tvStats)

        loadStats()
        loadBookings()
        setupSwipeToDelete()
    }
    override fun onCreateOptionsMenu(menu: android.view.Menu): Boolean {
        menuInflater.inflate(R.menu.top_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_signout -> {
                com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
                val intent = android.content.Intent(this, MainActivity::class.java)
                intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    private fun loadStats() {
        firestoreHelper.getUserCount { userCount ->
            firestoreHelper.getBookingCount { bookingCount ->
                statsText.text = "👥 Users: $userCount   📋 Bookings: $bookingCount"
            }
        }
    }

    private fun loadBookings() {
        firestoreHelper.getAllBookings { result ->
            bookings = result.toMutableList()
            adapter = list(bookings)
            recyclerView.layoutManager = LinearLayoutManager(this)
            recyclerView.adapter = adapter
        }
    }

    private fun setupSwipeToDelete() {
        val itemTouchHelper = ItemTouchHelper(object :
            ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {

            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder) = false

            override fun onSwiped(vh: RecyclerView.ViewHolder, direction: Int) {
                val position = vh.adapterPosition
                firestoreHelper.getBookingIdByPosition(position) { docId ->
                    if (docId != null) {
                        firestoreHelper.deleteBookingById(docId) { success ->
                            if (success) {
                                adapter.removeItem(position)
                                Toast.makeText(this@Admin, "✅ Booking deleted", Toast.LENGTH_SHORT).show()
                                loadStats()
                            } else {
                                Toast.makeText(this@Admin, "❌ Delete failed", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        Toast.makeText(this@Admin, "❌ Could not find booking ID", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })

        itemTouchHelper.attachToRecyclerView(recyclerView)
    }
}
