package ru.university.lab6

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.ui.res.dimensionResource

class ComposeActivity : LoggedActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val width = calculateWindowSizeClass(this@ComposeActivity).widthSizeClass
            Lab6App(
                columns = if (width == WindowWidthSizeClass.Compact) 1 else 2,
                screenPadding = dimensionResource(R.dimen.screen_padding),
                onOpenViews = { finish() }
            )
        }
    }
}
