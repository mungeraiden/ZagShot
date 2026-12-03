package com.zybooks.zagshot

import android.content.Intent
import android.os.Bundle
import android.view.ContextMenu
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.appbar.MaterialToolbar
import java.io.File
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale
import android.widget.Button
import android.provider.MediaStore

class MainActivity : AppCompatActivity() {
    private lateinit var cameraButton: Button
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val photosFile = File(filesDir, "photos.csv")

        //creates the photos.csv in the files dir if it does not already exist
        if(!photosFile.exists()){
            assets.open("photo_history/photos.csv").use { source ->
                photosFile.outputStream().use { destination ->
                    source.copyTo(destination)
                }
            }
        }


        val assetsImagePath = "photo_history/images"
        val destinationDir = File(filesDir, "images")
        destinationDir.mkdirs()
        //copies every photo in the assets folder into the files dir
        for(filename in assets.list(assetsImagePath).orEmpty()){
            val destination = File(destinationDir, filename)

            if(!destination.exists()){
                assets.open("$assetsImagePath/$filename").use { source ->
                    destination.outputStream().use { output ->
                        source.copyTo(output)
                    }
                }
            }
        }


        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        cameraButton = findViewById(R.id.camera_button)

        cameraButton.setOnClickListener {
            val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            startActivity(cameraIntent)
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val toolbar: MaterialToolbar = findViewById(R.id.top_app_bar)
        setSupportActionBar(toolbar)

        val targetDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val matchingDate = assets.open("prompts/prompts.csv").bufferedReader().useLines { lines ->
            lines.drop(1).firstOrNull { line -> line.substringBefore(",") == targetDate }
                ?.let { line ->
                    val (date, prompt, latitude, longitude) = line.split(",", limit = 4)
                    PromptEntry(date, prompt, latitude.toDouble(), longitude.toDouble(),)
                }
        }
        val promptDisplay = findViewById<TextView>(R.id.daily_prompt_display)
        promptDisplay.text = getString(R.string.placeholder_prompt, matchingDate!!.prompt)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
//        return super.onCreateOptionsMenu(menu)
        menuInflater.inflate(R.menu.context_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
//        return super.onOptionsItemSelected(item)
        return when (item.itemId){
            R.id.action_calendar -> {
                val intent = Intent(this, CalendarView::class.java)
                startActivity(intent)
                true
            }
            R.id.action_hint -> {
                val intent = Intent(this, HintActivity::class.java)
                startActivity(intent)
                true    
            }
            R.id.action_settings -> {
                val intent = Intent(this, SettingsActivity::class.java)
                startActivity(intent)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }



}