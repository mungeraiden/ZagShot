package com.zybooks.zagshot

import android.content.Intent
import android.icu.util.Calendar
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.CalendarView
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.enableEdgeToEdge
import androidx.annotation.OptIn
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import com.google.android.material.appbar.MaterialToolbar
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CalendarView : AppCompatActivity() {
    @OptIn(UnstableApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_calendar_view)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.calendar_view)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val calendar = findViewById<android.widget.CalendarView>(R.id.calendar)
        val targetDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        //opens the photos csv ignores the first line than searches until it finds the matching date and creates a new object containing all data stored in that line
        val matchingPhoto = File(filesDir, "photos.csv").bufferedReader().useLines { lines ->
            lines.drop(1).firstOrNull { line -> line.substringBefore(",") == targetDate }
                ?.let { line ->
                    val (date, image, latitude, longitude, status) = line.split(",", limit = 5)
                    PhotoEntry(date, image, latitude.toDouble(), longitude.toDouble(), status)
                }

        }

        if(matchingPhoto != null) {
            calendar.maxDate = System.currentTimeMillis()
        }else{
            val yesterday = Calendar.getInstance()
            yesterday.add(Calendar.DAY_OF_MONTH, -1)
            calendar.maxDate = yesterday.timeInMillis
        }

        calendar.setOnDateChangeListener { _, year, month, day ->
            val selectDate = "${month +1}/$day/$year"
            val intent = Intent(this, DateView::class.java)
            intent.putExtra("select_date", selectDate)
            startActivity(intent)
        }

        val toolbar: MaterialToolbar = findViewById(R.id.top_app_bar)

        toolbar.setNavigationIcon(
            androidx.appcompat.R.drawable.abc_ic_ab_back_material
        )

        toolbar.setNavigationOnClickListener {
            finish()
        }

        val photos = getPhotoFiles()
        val slideshowVideo = findViewById<VideoView>(R.id.slideshow_video)

        if (photos.isEmpty()) {
            Log.d("CalendarView", "No successful photos available for slideshow")
        } else {
            val clips = photos.map { photo ->
                val mediaItem = MediaItem.Builder()
                    .setUri(Uri.fromFile(photo))
                    .setImageDurationMs(1000)
                    .build()

                EditedMediaItem.Builder(mediaItem)
                    .setFrameRate(30)
                    .build()
            }

            val sequence = EditedMediaItemSequence.withVideoFrom(clips)
            val composition = Composition.Builder(sequence).build()

            val outputFile = File(cacheDir, "slideshow.mp4")

            slideshowVideo.setOnClickListener {
                slideshowVideo.seekTo(0)
                slideshowVideo.start()
            }

            val transformer = Transformer.Builder(this)
                .addListener(object : Transformer.Listener {
                    override fun onCompleted(
                        composition: Composition,
                        exportResult: ExportResult
                    )
                    {
                        super.onCompleted(composition, exportResult)

                        slideshowVideo.setOnPreparedListener {
                            slideshowVideo.seekTo(0)
                            slideshowVideo.start()
                        }

                        slideshowVideo.setVideoPath(outputFile.absolutePath)
                    }
                    override fun onError(
                        composition: Composition,
                        exportResult: ExportResult,
                        exportException: androidx.media3.transformer.ExportException
                    ) {
                        super.onError(composition, exportResult, exportException)
                        Log.e("CalendarView", "Slideshow export failed", exportException)
                    }
                })
                .build()

            transformer.start(composition, outputFile.absolutePath)
        }

        slideshowVideo.setOnLongClickListener {
            val videoFile = File(cacheDir, "slideshow.mp4")

            if (!videoFile.exists() || videoFile.length() == 0L) {
                Toast.makeText(
                    this,
                    "Slideshow is not ready yet.",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                val uri = FileProvider.getUriForFile(
                    this,
                    "$packageName.fileprovider",
                    videoFile
                )

                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "video/mp4"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

                startActivity(Intent.createChooser(shareIntent, "Share Video"))
            }

            true
        }
    }

    private fun getPhotoFiles(): List<File> {
        val csvFile = File(filesDir, "photos.csv")

        if (!csvFile.exists()) {
            return emptyList()
        }

        return csvFile.readLines()
            .drop(1)
            .mapNotNull { line ->
                val columns = line.split(",", limit = 5)

                if (columns.size < 5) {
                    return@mapNotNull null
                }

                val imagePath = columns[1]
                val status = columns[4]

                if (status != "pass") {
                    return@mapNotNull null
                }

                val photoFile = File(filesDir, imagePath)

                if (photoFile.exists()) photoFile else null
            }
    }
}