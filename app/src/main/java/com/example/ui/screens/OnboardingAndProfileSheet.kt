package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R

@Composable
fun OnboardingAndProfileForm(
    isInitialOnboarding: Boolean,
    defaultMakePrimary: Boolean = true,
    onSave: (
        name: String,
        birthDate: String,
        birthTime: String,
        timezoneId: String,
        utcOffsetMinutes: Int,
        placeLabel: String,
        goals: String,
        offering: String,
        seeking: String,
        makePrimary: Boolean,
    ) -> Unit,
    onCancel: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var name by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("1990-06-15") }
    var birthTime by remember { mutableStateOf("14:30") }
    var placeLabel by remember { mutableStateOf("New York, NY") }
    var timezoneId by remember { mutableStateOf("America/New_York") }
    var utcOffsetText by remember { mutableStateOf("-240") }
    var goals by remember { mutableStateOf("") }
    var offering by remember { mutableStateOf("") }
    var seeking by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surface,
                    )
                )
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (isInitialOnboarding) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                        .clip(MaterialTheme.shapes.large)
                        .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_perspective_hero_1797458109672),
                        contentDescription = "Four-chart orbital coordinate observatory banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.15f),
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.88f),
                                    )
                                )
                            )
                            .padding(16.dp),
                        contentAlignment = Alignment.BottomStart,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Proportion of Perspective",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "Initialize your 4-chart coordinate baseline, ontological graph, and adaptive Digital Twin.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = if (defaultMakePrimary) "Add Primary Profile" else "Add Resonance Peer Profile",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = MaterialTheme.shapes.medium,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Astronomical Birth Coordinates",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        OutlinedButton(
                            onClick = {
                                name = if (defaultMakePrimary) "Sage Explorer" else "Collaborator"
                                birthDate = if (defaultMakePrimary) "1990-06-15" else "1992-11-08"
                                birthTime = if (defaultMakePrimary) "14:30" else "09:15"
                                placeLabel = if (defaultMakePrimary) "New York, NY" else "Chicago, IL"
                                timezoneId = if (defaultMakePrimary) "America/New_York" else "America/Chicago"
                                utcOffsetText = if (defaultMakePrimary) "-240" else "-360"
                                goals = "Systems synthesis, primitive modeling, and collaborative cultivation"
                                offering = "Structural mapping and analytical framing"
                                seeking = "Embodied experimentation and acoustic perspective"
                                errorMsg = null
                            },
                            modifier = Modifier.testTag("fill_sample_profile_btn"),
                        ) {
                            Text("Use Sample")
                        }
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Name / Twin Identifier") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = birthDate,
                            onValueChange = { birthDate = it },
                            label = { Text("Date (YYYY-MM-DD)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("profile_date_input"),
                        )
                        OutlinedTextField(
                            value = birthTime,
                            onValueChange = { birthTime = it },
                            label = { Text("Time (HH:MM)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("profile_time_input"),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = placeLabel,
                            onValueChange = { placeLabel = it },
                            label = { Text("City / Place") },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f),
                        )
                        OutlinedTextField(
                            value = utcOffsetText,
                            onValueChange = { utcOffsetText = it },
                            label = { Text("UTC Offset (min)") },
                            singleLine = true,
                            modifier = Modifier.weight(0.8f),
                        )
                    }

                    OutlinedTextField(
                        value = timezoneId,
                        onValueChange = { timezoneId = it },
                        label = { Text("Timezone ID (e.g. America/New_York)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = goals,
                        onValueChange = { goals = it },
                        label = { Text("Goals & Inquiry Focus (optional)") },
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = offering,
                            onValueChange = { offering = it },
                            label = { Text("Strength / Offering") },
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = seeking,
                            onValueChange = { seeking = it },
                            label = { Text("Seeking / Learning") },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    errorMsg?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (onCancel != null) {
                            OutlinedButton(
                                onClick = onCancel,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Cancel")
                            }
                        }
                        Button(
                            onClick = {
                                val dateOk = Regex("""\d{4}-\d{2}-\d{2}""").matches(birthDate.trim())
                                val timeOk = Regex("""\d{2}:\d{2}""").matches(birthTime.trim())
                                val offset = utcOffsetText.trim().toIntOrNull()
                                if (!dateOk || !timeOk || offset == null) {
                                    errorMsg = "Enter YYYY-MM-DD date, HH:MM time, and numeric UTC offset minutes."
                                } else {
                                    errorMsg = null
                                    onSave(
                                        name.ifBlank { "Explorer" },
                                        birthDate.trim(),
                                        birthTime.trim(),
                                        timezoneId.trim().ifBlank { "UTC" },
                                        offset,
                                        placeLabel.trim(),
                                        goals.trim(),
                                        offering.trim(),
                                        seeking.trim(),
                                        defaultMakePrimary,
                                    )
                                }
                            },
                            modifier = Modifier.weight(1.4f).testTag("save_profile_btn"),
                        ) {
                            Text("Calculate 4 Charts & Initialize")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
