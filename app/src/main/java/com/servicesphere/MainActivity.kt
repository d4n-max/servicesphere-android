package com.servicesphere

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.servicesphere.ui.ServiceSphereApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        // Android 15+ (target 35/36) always draws edge-to-edge. Opt in explicitly so
        // every API level behaves the same and status/nav bar icons stay dark on the
        // app's light surfaces.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContent { ServiceSphereApp(initialJobId = intent.getStringExtra(EXTRA_JOB_ID)) }
    }

    companion object {
        const val EXTRA_JOB_ID = "job_id"
    }
}
