package com.zybooks.zagshot

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.material.appbar.MaterialToolbar

class DateView : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_date_view)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.date_view)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val date = intent.getStringExtra("select_date")

        val dateDisplay = findViewById<MaterialToolbar>(R.id.top_app_bar)
        dateDisplay.title = date


        dateDisplay.setNavigationIcon(
            androidx.appcompat.R.drawable.abc_ic_ab_back_material
        )

        dateDisplay.setNavigationOnClickListener {
            finish()
        }


        val map = findViewById<android.webkit.WebView>(R.id.old_location_map)

        map.settings.javaScriptEnabled = true
        map.webViewClient = android.webkit.WebViewClient()

        map.loadUrl(    "https://www.openstreetmap.org/export/embed.html" +
                "?bbox=-117.4100%2C47.6590%2C-117.3880%2C47.6730" +
                "&layer=mapnik" +
                "&marker=47.6658307%2C-117.3990774")
    }
}