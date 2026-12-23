package com.digitalalibi.chronologer.ui.investigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.digitalalibi.chronologer.data.local.entity.InvestigationEntity
import com.digitalalibi.chronologer.theme.*
import com.digitalalibi.chronologer.ui.components.ForensicTopBar
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun InvestigationScreen(
    viewModel: InvestigationViewModel,
    onSelectInvestigation: (String) -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US) }

    LaunchedEffect(state.errorMessage, state.successMessage) {
        state.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
        state.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        topBar = {
            ForensicTopBar(
                title = "INVESTIGATIONS",
                subtitle = "Active Case Registry",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { viewModel.openCreateDialog() }) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "New Case",
                            tint = ForensicCyan
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = ForensicBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            if (state.investigations.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = null,
                            tint = TextTertiary,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No investigations registered.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.openCreateDialog() },
                            colors = ButtonDefaults.buttonColors(containerColor = ForensicCyan),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("Create Investigation", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.investigations) { inv ->
                        InvestigationCard(
                            investigation = inv,
                            dateFormat = dateFormat,
                            onSelect = {
                                onSelectInvestigation(inv.investigationId)
                                onBack()
                            },
                            onDelete = { viewModel.deleteInvestigation(inv.investigationId) }
                        )
                    }
                }
            }
        }

        if (state.showCreateDialog) {
            CreateInvestigationDialog(
                onDismiss = { viewModel.closeCreateDialog() },
                onConfirm = { title, ref, notes, lat, lon, start, end, radius ->
                    viewModel.createInvestigation(title, ref, notes, lat, lon, start, end, radius)
                }
            )
        }
    }
}

@Composable
fun InvestigationCard(
    investigation: InvestigationEntity,
    dateFormat: SimpleDateFormat,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        colors = CardDefaults.cardColors(containerColor = ForensicSurface),
        shape = RoundedCornerShape(8.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(ForensicCardBorder)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = investigation.caseReference,
                    style = MaterialTheme.typography.titleMedium,
                    color = ForensicCyan,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = TextTertiary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = investigation.title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))
            val context = androidx.compose.ui.platform.LocalContext.current
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Scene: ${investigation.crimeSceneLatitude}, ${investigation.crimeSceneLongitude} (±${investigation.radiusMeters.toInt()}m)",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = {
                        com.digitalalibi.chronologer.ui.common.MapLauncher.openCoordinates(
                            context,
                            investigation.crimeSceneLatitude,
                            investigation.crimeSceneLongitude,
                            "Crime Scene: ${investigation.title}"
                        )
                    },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    shape = RoundedCornerShape(4.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = androidx.compose.ui.graphics.SolidColor(ForensicCyan)
                    ),
                    modifier = Modifier.height(26.dp)
                ) {
                    Icon(Icons.Default.Place, contentDescription = null, tint = ForensicCyan, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Map", color = ForensicCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Window: ${dateFormat.format(Date(investigation.incidentStart))} → ${dateFormat.format(Date(investigation.incidentEnd))}",
                style = MaterialTheme.typography.bodySmall,
                color = TextTertiary
            )
        }
    }
}

@Composable
fun CreateInvestigationDialog(
    onDismiss: () -> Unit,
    onConfirm: (
        title: String,
        caseReference: String,
        notes: String,
        latitude: String,
        longitude: String,
        startMs: Long,
        endMs: Long,
        radius: String
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var caseRef by remember { mutableStateOf("CR-${(1000..9999).random()}-FORENSICS") }
    var notes by remember { mutableStateOf("") }
    var latitude by remember { mutableStateOf("37.774929") }
    var longitude by remember { mutableStateOf("-122.419416") }
    var radius by remember { mutableStateOf("500") }

    val now = remember { System.currentTimeMillis() }
    var startOffsetHours by remember { mutableStateOf("4") }
    var endOffsetHours by remember { mutableStateOf("2") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = ForensicSurface),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = androidx.compose.ui.graphics.SolidColor(ForensicCardBorder)
            )
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "NEW FORENSIC INVESTIGATION",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Case Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = caseRef,
                    onValueChange = { caseRef = it },
                    label = { Text("Case Reference") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = latitude,
                        onValueChange = { latitude = it },
                        label = { Text("Scene Latitude") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = longitude,
                        onValueChange = { longitude = it },
                        label = { Text("Scene Longitude") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = radius,
                    onValueChange = { radius = it },
                    label = { Text("Proximity Radius (meters)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startOffsetHours,
                        onValueChange = { startOffsetHours = it },
                        label = { Text("Start (Hours Ago)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = endOffsetHours,
                        onValueChange = { endOffsetHours = it },
                        label = { Text("End (Hours Ago)") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Forensic Notes") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = TextTertiary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val startH = startOffsetHours.toDoubleOrNull() ?: 4.0
                            val endH = endOffsetHours.toDoubleOrNull() ?: 2.0
                            val startMs = now - (startH * 3600 * 1000).toLong()
                            val endMs = now - (endH * 3600 * 1000).toLong()
                            onConfirm(title, caseRef, notes, latitude, longitude, startMs, endMs, radius)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ForensicCyan),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text("Save Case", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
