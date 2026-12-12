package com.zybooks.zagshot
import com.google.android.material.appbar.MaterialToolbar
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import android.widget.TextView

class HintActivity : AppCompatActivity() {
    private var targetLatitude = 0.0
    private var targetLongitude = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_hint)
        targetLatitude = intent.getDoubleExtra("targetLatitude", 0.0)
        targetLongitude = intent.getDoubleExtra("targetLongitude", 0.0)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val toolbar: MaterialToolbar = findViewById(R.id.top_app_bar)
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        val revealButton: MaterialButton = findViewById(R.id.reveal_hint_button)
        val hintText: TextView = findViewById(R.id.hint_text)

        revealButton.setOnClickListener {
            val quadrant = getQuadrant(targetLatitude, targetLongitude)

            hintText.text = "This challenge is in the $quadrant quadrant of campus."
            revealButton.isEnabled = false
        }

    }

    private fun getQuadrant(latitude: Double, longitude: Double): String {
        val centerLatitude = 47.66615588
        val centerLongitude = -117.40292797

        val north = latitude >= centerLatitude
        val east = longitude >= centerLongitude

        return when {
            north && east -> "Northeast"
            north && !east -> "Northwest"
            !north && east -> "Southeast"
            else -> "Southwest"
        }
    }
}