package com.cliniko.app
import android.content.Intent
import androidx.cardview.widget.CardView
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.widget.Toolbar
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.analytics.FirebaseAnalytics

class appointment : AppCompatActivity() {
    private lateinit var analytics: FirebaseAnalytics

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_appointment)
        val toolbar = findViewById<Toolbar>(R.id.topToolbar)
        setSupportActionBar(toolbar)

        analytics = FirebaseAnalytics.getInstance(this)

        val xrayCard = findViewById<CardView>(R.id.xrayCard)
        val bloodTestCard = findViewById<CardView>(R.id.bloodTestCard)
        val sonographyCard = findViewById<CardView>(R.id.sonographyCard)


        xrayCard.setOnClickListener {
            logTestSelection("X-Ray")
            goToDayPage("X-Ray")
        }

        bloodTestCard.setOnClickListener {
            logTestSelection("Blood Test")
            goToDayPage("Blood Test")
        }

        sonographyCard.setOnClickListener {
            logTestSelection("Sonography")
            goToDayPage("Sonography")
        }
    }

    private fun goToDayPage(category: String) {
        val intent = Intent(this, day::class.java)
        intent.putExtra("category", category)
        startActivity(intent)
    }

    private fun logTestSelection(category: String) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, category)
        }
        analytics.logEvent("test_selected", bundle)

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
}
