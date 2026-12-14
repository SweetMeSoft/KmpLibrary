package com.sweetmesoft.kmptestapp.screens.layouts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import com.sweetmesoft.kmpbase.base.BaseScreen
import com.sweetmesoft.kmpbase.base.BaseViewModel.Companion.navigator

class LayoutsScreen : Screen {
    @Composable
    override fun Content() {
        var roundedCorners by remember { mutableStateOf(true) }
        var showHeader by remember { mutableStateOf(false) }
        var cornerRadius by remember { mutableStateOf(32.dp) }

        BaseScreen(
            title = "Screen Layouts",
            showTop = true,
            toolbarColor = MaterialTheme.colorScheme.primary,
            onToolbarColor = MaterialTheme.colorScheme.onPrimary,
            statusDarkIcons = false,
            roundedCorners = roundedCorners,
            cornerRadius = cornerRadius,
            header = if (showHeader) {
                {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = "Header Inside Toolbar Area",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Inherits onToolbarColor automatically",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            } else {
                null
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Interactive Preview",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Rounded Corners", fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "roundedCorners = $roundedCorners",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Switch(
                                checked = roundedCorners,
                                onCheckedChange = { roundedCorners = it }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Toolbar Header", fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "header = ${if (showHeader) "Composable" else "null"}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Switch(
                                checked = showHeader,
                                onCheckedChange = { showHeader = it }
                            )
                        }

                        if (roundedCorners) {
                            Text("Corner Radius", fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(16.dp, 24.dp, 32.dp).forEach { radius ->
                                    FilterChip(
                                        selected = cornerRadius == radius,
                                        onClick = { cornerRadius = radius },
                                        label = { Text("${radius.value.toInt()} dp") }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Standalone Screen Examples",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                OutlinedButton(
                    onClick = { navigator.push(StandardLayoutExampleScreen()) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Standard Screen (roundedCorners = false)")
                }

                Button(
                    onClick = { navigator.push(RoundedLayoutExampleScreen()) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Rounded Corners Only (no header)")
                }

                Button(
                    onClick = { navigator.push(RoundedWithHeaderExampleScreen()) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Rounded Corners + Header + Scrollable List")
                }
            }
        }
    }
}

class StandardLayoutExampleScreen : Screen {
    @Composable
    override fun Content() {
        BaseScreen(
            title = "Standard Layout",
            showTop = true,
            toolbarColor = MaterialTheme.colorScheme.primary,
            onToolbarColor = MaterialTheme.colorScheme.onPrimary,
            statusDarkIcons = false,
            roundedCorners = false
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Flat Top Edge",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "This is the default BaseScreen behavior (roundedCorners = false, header = null).",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

class RoundedLayoutExampleScreen : Screen {
    @Composable
    override fun Content() {
        BaseScreen(
            title = "Rounded Layout",
            showTop = true,
            toolbarColor = MaterialTheme.colorScheme.primary,
            onToolbarColor = MaterialTheme.colorScheme.onPrimary,
            statusDarkIcons = false,
            roundedCorners = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Rounded Top Corners",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "The toolbar color extends behind the top rounded corners without an extra header.",
                    style = MaterialTheme.typography.bodyMedium
                )
                repeat(3) { index ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Card Item ${index + 1}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Sample content inside the rounded surface container.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

class RoundedWithHeaderExampleScreen : Screen {
    @Composable
    override fun Content() {
        val locations = remember {
            listOf(
                "Arena Chenier" to "8200 Av. Chenier, Anjou, QC",
                "Arena de Mascouche" to "840 Rue Brien, Mascouche, QC",
                "Camping Domaine" to "4230 Rang De La Riviere N",
                "Complex Sportif Saint Jean" to "12640 Boul. Gouin E, Montreal, QC",
                "Complexe Aquatique" to "5115 Rue des Galets, Saint-Leonard",
                "CoolBox Domaine" to "4230 Rang De La Riviere N",
                "Dome Hebert" to "7775 Rue Colbert, Montreal, QC",
                "Parc Olympique" to "4545 Av. Pierre-De Coubertin, Montreal, QC"
            )
        }

        BaseScreen(
            title = "Service Points",
            showTop = true,
            toolbarColor = MaterialTheme.colorScheme.primary,
            onToolbarColor = MaterialTheme.colorScheme.onPrimary,
            statusDarkIcons = false,
            roundedCorners = true,
            header = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                ) {
                    Text(
                        text = "SODEM",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Active service locations",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.navigationBars),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(locations) { (name, address) ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = address,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}
