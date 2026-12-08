package com.example.sicedroid

import android.content.pm.ApplicationInfo
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.sicedroid.db.AndroidDriverFactory
import com.example.sicedroid.db.SqlDelightLocalDataSource
import com.example.sicedroid.notifications.AndroidNotifier

class MainActivity : ComponentActivity() {
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _: Boolean -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val demoRequested = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0 &&
            intent.getBooleanExtra("demo_academic", false)
        AndroidNotifier.init(applicationContext)

        if (!demoRequested) requestNotificationPermission()

        val dataSource = SqlDelightLocalDataSource(AndroidDriverFactory(applicationContext))
        setContent {
            App(localDataSource = dataSource, allowDemo = demoRequested, startInDemo = demoRequested)
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
