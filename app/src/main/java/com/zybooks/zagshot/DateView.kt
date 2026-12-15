package com.zybooks.zagshot

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.material.appbar.MaterialToolbar
import java.io.File
import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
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

        //saves the date that was passed from the calendar view
        val date = intent.getStringExtra("select_date")

        val dateDisplay = findViewById<MaterialToolbar>(R.id.top_app_bar)
        dateDisplay.title = date


        dateDisplay.setNavigationIcon(
            androidx.appcompat.R.drawable.abc_ic_ab_back_material
        )

        dateDisplay.setNavigationOnClickListener {
            finish()
        }

        //takes the selected date and puts it into the format of date found in the csv
        val targetDateSplit = date?.split("/") ?: return
        if(targetDateSplit.size != 3) return

        val (month, day, year) = targetDateSplit
        val targetDate = "$year-${month.padStart(2,'0')}-${day.padStart(2,'0')}"

        //opens the photos csv ignores the first line than searches until it finds the matching date and creates a new object containing all data stored in that line
        val matchingPhoto = File(filesDir, "photos.csv").bufferedReader().useLines { lines ->
            lines.drop(1).firstOrNull { line -> line.substringBefore(",") == targetDate }
                ?.let { line ->
                    val (date, image, latitude, longitude, status) = line.split(",", limit = 5)
                    PhotoEntry(date, image, latitude.toDouble(), longitude.toDouble(), status)
                }

        }


        val map = findViewById<android.webkit.WebView>(R.id.old_location_map)

        map.settings.javaScriptEnabled = true
        map.webViewClient = android.webkit.WebViewClient()

        //opens the prompts csv and searches for matching date and then saves all its lines data
        val matchingDate = assets.open("prompts/prompts.csv").bufferedReader().useLines { lines ->
            lines.drop(1).firstOrNull { line -> line.substringBefore(",") == targetDate }
                ?.let { line ->
                    val (date, prompt, latitude, longitude) = line.split(",", limit = 4)
                    PromptEntry(date, prompt, latitude.toDouble(), longitude.toDouble(),)
                }
        }

        //sets the coordinates to the proper location and the distance zoomed out on the map
        val longitude = matchingDate!!.longitude
        val latitude = matchingDate.latitude

        val west = longitude - 0.003
        val east = longitude + 0.003
        val north = latitude + 0.001
        val south = latitude - 0.001

        val url = "https://www.openstreetmap.org/export/embed.html" +
                "?bbox=${west}%2C${south}%2C${east}%2C${north}" +
                "&layer=mapnik" +
                "&marker=$latitude%2C$longitude"
        android.util.Log.d("ZagShotMap", "lat=$latitude, lon=$longitude, url=$url")
        map.loadUrl(url)

        val pic = findViewById<ImageView>(R.id.display_old_photo)
        val result = findViewById<TextView>(R.id.challenge_result)
        if(matchingPhoto != null){
            val photoFile = File(filesDir, matchingPhoto.image)
            val bitmap = BitmapFactory.decodeFile(photoFile.absolutePath)

            val exif = ExifInterface(photoFile.absolutePath)
            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )

            val matrix = Matrix()

            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            }

            val correctedBitmap = if (!matrix.isIdentity) {
                Bitmap.createBitmap(
                    bitmap,
                    0,
                    0,
                    bitmap.width,
                    bitmap.height,
                    matrix,
                    true
                )
            } else {
                bitmap
            }

            pic.setImageBitmap(correctedBitmap)
            result.setText("Challenge " + matchingPhoto.status + "ed")
        }else{
            android.util.Log.d("ZagShotPhoto", "No CSV row matched date [$targetDate]")
        }

        val text = findViewById<TextView>(R.id.prompt_daily_display)

        text.text = getString(R.string.default_prompt, matchingDate.prompt)


        pic.setOnLongClickListener {
            if (matchingPhoto != null) {
                val imageFile = File(filesDir, matchingPhoto.image)

                if (imageFile.exists()) {
                    val uri = FileProvider.getUriForFile(
                        this,
                        "$packageName.fileprovider",
                        imageFile
                    )

                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "image/*"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }

                    startActivity(Intent.createChooser(shareIntent, "Share Photo"))
                } else {
                    android.util.Log.e(
                        "ZagShotShare",
                        "Image file not found: ${imageFile.absolutePath}"
                    )
                }
            }
            true
        }
        }
}