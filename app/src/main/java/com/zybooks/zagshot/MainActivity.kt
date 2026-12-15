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
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import android.widget.Toast
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.FusedLocationProviderClient
import android.annotation.SuppressLint
import android.graphics.BitmapFactory
import android.icu.util.Calendar
import android.util.Log
import android.widget.ImageView
import org.w3c.dom.Text
import com.google.android.gms.location.Priority
import androidx.exifinterface.media.ExifInterface
import android.graphics.Matrix
import android.graphics.Bitmap
class MainActivity : AppCompatActivity() {
    private lateinit var cameraButton: Button
    private var currentPhotoFile: File? = null

    private lateinit var fusedLocationClient: com.google.android.gms.location.FusedLocationProviderClient


    private var targetLatitude = 0.0
    private var targetLongitude = 0.0

    private val takePictureLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->

            val photoFile = currentPhotoFile
            currentPhotoFile = null

            if (success && photoFile != null) {
                getCurrentLocation { latitude, longitude ->
                    val results = FloatArray(1)

                    android.location.Location.distanceBetween(
                        latitude,
                        longitude,
                        targetLatitude,
                        targetLongitude,
                        results
                    )

                    val status = if (results[0] <= 30.48) "pass" else "fail"

                    savePhotoToCsv(photoFile, latitude, longitude, status)
                    updateStreak()
                    refreshTodayPhoto()

                    Toast.makeText(
                        this,
                        "Photo $status!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

    private fun savePhotoToCsv(
        photoFile: File,
        latitude: Double,
        longitude: Double,
        status: String
    ) {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val imagePath = "images/${photoFile.name}"

        val csvFile = File(filesDir, "photos.csv")

        csvFile.appendText(
            "$date,$imagePath,$latitude,$longitude,$status\n"
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        val streakFile = File(filesDir, "streak.csv")
        if(!streakFile.exists()){
            assets.open("streakFolder/streak.csv").use { source ->
                streakFile.outputStream().use { destination ->
                    source.copyTo(destination)
                }
            }
        }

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
            checkLocationPermission()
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
        targetLatitude = matchingDate!!.latitude
        targetLongitude = matchingDate.longitude
        val promptDisplay = findViewById<TextView>(R.id.daily_prompt_display)
        promptDisplay.text = getString(R.string.placeholder_prompt, matchingDate!!.prompt)

        val yesterday = java.util.Calendar.getInstance()
        yesterday.add(Calendar.DAY_OF_MONTH,-1)
        val targetYesterday = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(yesterday.time)

        val matchingToday = File(filesDir, "photos.csv").bufferedReader().useLines { lines ->
            lines.drop(1).firstOrNull { line -> line.substringBefore(",") == targetDate }
        }
        val matchingYesterdate = File(filesDir, "photos.csv").bufferedReader().useLines { lines ->
            lines.drop(1).firstOrNull { line -> line.substringBefore(",") == targetYesterday }
        }
        val streak = findViewById<TextView>(R.id.streak_display)
        if(matchingToday == null && matchingYesterdate == null ){
            val csvFile = File(filesDir, "streak.csv")
            csvFile.writeText("0")
            streak.setText("Take today's photo to start your streak")
        }else{
            val csvFile = File(filesDir, "streak.csv")
            val streak = findViewById<TextView>(R.id.streak_display)
            val streakNum = csvFile.readText().trim()
            streak.setText("You have a " + streakNum + " day streak")
        }

        val pic = findViewById<ImageView>(R.id.today_photo)
        pic.setOnLongClickListener {
            val matchingPhoto = File(filesDir, "photos.csv").bufferedReader().useLines { lines ->
                lines.drop(1).firstOrNull { line -> line.substringBefore(",") == targetDate }
                    ?.let { line ->
                        val (date, image, latitude, longitude, status) = line.split(",", limit = 5)
                        PhotoEntry(date, image, latitude.toDouble(), longitude.toDouble(), status)
                    }
            }
            val fileLocation = matchingPhoto?.image
            if (matchingPhoto != null) {
                val imageFile = File(filesDir, "images/$fileLocation")

                val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", imageFile)

                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/*"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

                startActivity(Intent.createChooser(shareIntent, "Share Photo"))
            }
            true
        }

        refreshTodayPhoto()
    }

    private fun updateStreak(){
        val csvFile = File(filesDir, "streak.csv")
        val oldNum = csvFile.readText().trim().toInt()
        csvFile.writeText((oldNum + 1).toString())

        val streak = findViewById<TextView>(R.id.streak_display)
        val streakNum = csvFile.readText().trim()
        streak.setText("You have a " + streakNum + " day streak")
    }
    private fun refreshTodayPhoto(){
        val pic = findViewById<ImageView>(R.id.today_photo)
        val targetDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val matchingPhoto = File(filesDir, "photos.csv").bufferedReader().useLines { lines ->
            lines.drop(1).firstOrNull { line -> line.substringBefore(",") == targetDate }
                ?.let { line ->
                    val (date, image, latitude, longitude, status) = line.split(",", limit = 5)
                    PhotoEntry(date, image, latitude.toDouble(), longitude.toDouble(), status)
                }

        }

        if(matchingPhoto != null){
//            val photoFile = File(filesDir, matchingPhoto.image)
//            val bitmap = BitmapFactory.decodeFile(photoFile.absolutePath)
//            pic.setImageBitmap(bitmap)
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
            }

            val rotatedBitmap = Bitmap.createBitmap(
                bitmap,
                0,
                0,
                bitmap.width,
                bitmap.height,
                matrix,
                true
            )

            pic.setImageBitmap(rotatedBitmap)
        }else{
            android.util.Log.d("ZagShotPhoto", "No CSV row matched date [$targetDate]")
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
//        return super.onCreateOptionsMenu(menu)
        menuInflater.inflate(R.menu.context_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
//        return super.onOptionsItemSelected(item)
        return when (item.itemId) {
            R.id.action_calendar -> {
                val intent = Intent(this, CalendarView::class.java)
                startActivity(intent)
                true
            }

            /*R.id.action_hint -> {
                val intent = Intent(this, HintActivity::class.java)
                startActivity(intent)
                true
            }*/

            R.id.action_hint -> {
                val intent = Intent(this, HintActivity::class.java)
                intent.putExtra("targetLatitude", targetLatitude)
                intent.putExtra("targetLongitude", targetLongitude)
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

    private fun openCamera() {
        val imagesDir = File(filesDir, "images")
        imagesDir.mkdirs()

        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val photoFile = File(imagesDir, "photo_$timestamp.jpg")

        currentPhotoFile = photoFile

        val photoUri = FileProvider.getUriForFile(
            this,
            "$packageName.fileprovider",
            photoFile
        )

        takePictureLauncher.launch(photoUri)
    }


    private fun checkLocationPermission() {
        val fineLocation = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        )

        val coarseLocation = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (fineLocation == PackageManager.PERMISSION_GRANTED ||
            coarseLocation == PackageManager.PERMISSION_GRANTED
        ) {
            val targetDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            if (!File(filesDir, "photos.csv").bufferedReader().useLines { lines ->
                    lines.drop(1).any { line -> line.substringBefore(",") == targetDate }}) {
                openCamera()
                }else{
                Log.d("ZagShot", "photo for today already exists")
                Toast.makeText(this, "Today's photo has already been taken.", Toast.LENGTH_SHORT).show()
                }
        } else {
            Toast.makeText(this, "Enable location in Settings first", Toast.LENGTH_SHORT).show()
        }
    }

    @SuppressLint("MissingPermission")
    private fun getCurrentLocation(onLocationReceived: (Double, Double) -> Unit) {
        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            null
        ).addOnSuccessListener { location ->
            if (location != null) {
                Log.d("ZagShot", "Current location: ${location.latitude}, ${location.longitude}")
                onLocationReceived(location.latitude, location.longitude)
            } else {
                Toast.makeText(this, "Unable to get current location.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}