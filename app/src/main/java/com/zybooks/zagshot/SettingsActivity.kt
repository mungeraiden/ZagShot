package com.zybooks.zagshot

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.appbar.MaterialToolbar
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SwitchCompat
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.core.content.ContextCompat

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val toolbar: MaterialToolbar = findViewById(R.id.top_app_bar)

        toolbar.setNavigationIcon(
            androidx.appcompat.R.drawable.abc_ic_ab_back_material
        )

        toolbar.setNavigationOnClickListener {
            finish()
        }

        val darkModeSwitch: SwitchCompat = findViewById(R.id.dark_mode_switch)
        darkModeSwitch.isChecked =
            AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES


        darkModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) {
                    AppCompatDelegate.MODE_NIGHT_YES
                } else {
                    AppCompatDelegate.MODE_NIGHT_NO
                }
            )
        }

        val locationSwitch: SwitchCompat = findViewById(R.id.location_switch)

        locationSwitch.isChecked =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        locationSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                val hasFinePermission =
                    ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED

                val hasCoarsePermission =
                    ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED

                if (hasFinePermission || hasCoarsePermission) {
                    locationSwitch.isChecked = true
                } else {
                    locationPermissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            } else {
                // Location use is disabled in the app.
                locationSwitch.isChecked = false
            }
        }

        val notificationsSwitch: SwitchCompat =
            findViewById(R.id.notifications_switch)

        notificationsSwitch.isChecked =
            DailyReminderScheduler.isEnabled(this) &&
                    (
                            android.os.Build.VERSION.SDK_INT < 33 ||
                                    ContextCompat.checkSelfPermission(
                                        this,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                            )

        notificationsSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                if (
                    android.os.Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    notificationPermissionLauncher.launch(
                        Manifest.permission.POST_NOTIFICATIONS
                    )
                } else {
                    DailyReminderScheduler.setEnabled(this, true)
                }
            } else {
                DailyReminderScheduler.setEnabled(this, false)
            }
        }

        val cameraSwitch: SwitchCompat =
            findViewById(R.id.camera_switch)

        cameraSwitch.isChecked =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED

        cameraSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                val hasPermission =
                    ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED

                if (hasPermission) {
                    cameraSwitch.isChecked = true
                } else {
                    cameraPermissionLauncher.launch(
                        Manifest.permission.CAMERA
                    )
                }
            } else {
                // Camera use is disabled in the app.
                cameraSwitch.isChecked = false
            }
        }
    }

    private val locationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val locationSwitch: SwitchCompat =
                findViewById(R.id.location_switch)

            val fineGranted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true

            val coarseGranted =
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            locationSwitch.isChecked = fineGranted || coarseGranted
        }

    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            val notificationsSwitch: SwitchCompat =
                findViewById(R.id.notifications_switch)

            notificationsSwitch.isChecked = isGranted

            if (isGranted) {
                DailyReminderScheduler.setEnabled(this, true)
            } else {
                DailyReminderScheduler.setEnabled(this, false)
            }
        }
    private val cameraPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            val cameraSwitch: SwitchCompat =
                findViewById(R.id.camera_switch)

            cameraSwitch.isChecked = isGranted
        }
}