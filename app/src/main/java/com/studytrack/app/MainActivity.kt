package com.studytrack.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studytrack.app.ui.navigation.StudyTrackNav
import com.studytrack.app.ui.theme.StudyTrackTheme

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as StudyTrackApplication

        setContent {
            val themeMode by app.userPreferences.themeMode.collectAsStateWithLifecycle()
            StudyTrackTheme(themeMode = themeMode) {
                StudyTrackNav(app = app)
            }
        }
    }
}
