package com.digitalalibi.chronologer.ui.scanner

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.digitalalibi.chronologer.theme.*
import com.digitalalibi.chronologer.ui.components.ForensicTopBar

@Composable
fun GalleryScannerScreen(
    viewModel: GalleryScannerViewModel,
    onNavigateToTimeline: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.values.any { it }
        if (granted) {
            viewModel.startScan()
        }
    }

    val requestPermissionsAndScan = {
        val permissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            permissions.add(Manifest.permission.ACCESS_MEDIA_LOCATION)
        }
        permissionLauncher.launch(permissions.toTypedArray())
    }

    Scaffold(
        topBar = {
            ForensicTopBar(
                title = "MEDIASTORE ACQUISITION",
                subtitle = "Authorized Device Storage Scanner",
                onBack = onBack
            )
        },
        containerColor = ForensicBackground
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Target Case Header
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ForensicSurface),
                    shape = RoundedCornerShape(8.dp),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(ForensicCardBorder)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "ACQUISITION TARGET",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextTertiary,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        if (state.activeInvestigation != null) {
                            Text(
                                text = state.activeInvestigation!!.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Case Ref: ${state.activeInvestigation!!.caseReference}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ForensicCyan,
                                fontFamily = FontFamily.Monospace
                            )
                        } else {
                            Text(
                                text = "No active investigation. Please create a case first.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ForensicAmber
                            )
                        }
                    }
                }
            }

            // Legal & Forensics Note
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ForensicSurfaceVariant),
                    shape = RoundedCornerShape(8.dp),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(ForensicCardBorder)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = ForensicCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "FORENSIC ACQUISITION PROTOCOL",
                                style = MaterialTheme.typography.bodySmall,
                                color = ForensicCyan,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "• Queries Android ContentResolver for image records in external storage.\n" +
                                        "• Requests ACCESS_MEDIA_LOCATION to prevent platform redaction of embedded GPS EXIF tags.\n" +
                                        "• Calculates SHA-256 integrity hash for each accessible item at time of ingestion.\n" +
                                        "• Never modifies or alters original photographic byte streams.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            // Scanner Controls
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ForensicSurface),
                    shape = RoundedCornerShape(8.dp),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(ForensicCardBorder)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (state.isScanning) {
                            CircularProgressIndicator(
                                color = ForensicCyan,
                                modifier = Modifier.size(42.dp)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Acquiring Media: ${state.processedCount} / ${state.totalFound}",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = state.currentFileName,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextTertiary,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.cancelScan() },
                                colors = ButtonDefaults.buttonColors(containerColor = ForensicRed),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text("Abort Acquisition", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = { requestPermissionsAndScan() },
                                colors = ButtonDefaults.buttonColors(containerColor = ForensicCyan),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.Black
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "Begin Forensic Scan",
                                    color = Color.Black,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (state.scanError != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = state.scanError!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = ForensicRed
                            )
                        }
                    }
                }
            }

            // Scan Results Summary
            if (state.scanSummary != null) {
                val sum = state.scanSummary!!
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = ForensicSurface),
                        shape = RoundedCornerShape(8.dp),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = androidx.compose.ui.graphics.SolidColor(ForensicGreen)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "ACQUISITION SUMMARY",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ForensicGreen,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = ForensicGreen
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            SummaryRow("Total Media Candidates Found:", "${sum.totalFound}")
                            SummaryRow("Successfully Parsed (Full EXIF):", "${sum.successCount}")
                            SummaryRow("Partially Parsed (Missing GPS/Time):", "${sum.partialCount}")
                            SummaryRow("Skipped Duplicates (Already Indexed):", "${sum.skippedDuplicates}")
                            SummaryRow("Inaccessible or Failed:", "${sum.failedCount}")

                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onNavigateToTimeline,
                                colors = ButtonDefaults.buttonColors(containerColor = ForensicGreen),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Inspect Evidence In Timeline", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(text = value, style = MaterialTheme.typography.bodySmall, color = TextPrimary, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
    }
}
