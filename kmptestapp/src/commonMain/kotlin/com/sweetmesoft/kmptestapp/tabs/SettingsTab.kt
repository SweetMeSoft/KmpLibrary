package com.sweetmesoft.kmptestapp.tabs

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sweetmesoft.kmpbase.base.BaseTab
import com.sweetmesoft.kmpbase.base.BaseTabOptions
import com.sweetmesoft.kmpbase.base.defaultBaseTabOptions
import com.sweetmesoft.kmptestapp.components.DefaultPlaceHolder
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Settings

class SettingsTab : BaseTab {
    override val baseOptions: BaseTabOptions
        @Composable get() = defaultBaseTabOptions(
            title = "Configuraciones",
            showTop = true,
            icon = rememberVectorPainter(image = TablerIcons.Outlined.Settings),
            toolbarColor = MaterialTheme.colorScheme.primary,
            onToolbarColor = MaterialTheme.colorScheme.onPrimary,
            statusDarkIcons = isSystemInDarkTheme(),
            roundedCorners = true,
            header = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                ) {
                    Text(
                        text = "Preferencias",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Rounded corners with header",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        )

    @Composable
    override fun Content() {
        DefaultPlaceHolder("Settings Tab (Rounded + Header)")
    }
}