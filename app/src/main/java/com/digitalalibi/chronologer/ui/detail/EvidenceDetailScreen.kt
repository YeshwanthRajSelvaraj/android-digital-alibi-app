package com.digitalalibi.chronologer.ui.detail

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalalibi.chronologer.data.model.ForensicClassification
import com.digitalalibi.chronologer.theme.*
import com.digitalalibi.chronologer.ui.components.ForensicTopBar
import com.digitalalibi.chronologer.ui.components.ImageThumbnail
import com.digitalalibi.chronologer.ui.components.StatusBadge
import com.digitalalibi.chronologer.ui.components.TimestampSourceBadge
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun EvidenceDetailScreen(
    viewModel: EvidenceDetailViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US) }

    LaunchedEffect(state.feedbackMessage) {
        state.feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearFeedback()
        }
    }

    Scaffold(
        topBar = {
            ForensicTopBar(
                title = "EVIDENCE DOSSIER",
                subtitle = state.evidence?.displayName ?: "Loading...",
                onBack = onBack
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = ForensicBackground
    ) { padding ->
        val evidence = state.evidence
        if (evidence == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ForensicCyan)
            }
            return@Scaffold
        }

        val analysis = state.analysis
        val classification = analysis?.classification ?: ForensicClassification.INCOMPLETE_METADATA

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Image Preview Header Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ForensicSurface),
                    shape = RoundedCornerShape(10.dp),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(ForensicCardBorder)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        ImageThumbnail(
                            uriString = evidence.mediaUri,
                            isSimulated = evidence.isSimulated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = evidence.displayName,
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )
                            StatusBadge(classification = classification)
                        }
                    }
                }
            }

            // Cryptographic Integrity Verification Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ForensicSurface),
                    shape = RoundedCornerShape(8.dp),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(ForensicPurple)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Security, contentDescription = null, tint = ForensicPurple, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "CRYPTOGRAPHIC INTEGRITY",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForensicPurple,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (state.isVerifyingIntegrity) {
                                CircularProgressIndicator(color = ForensicPurple, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "SHA-256 Digest: ${evidence.sha256 ?: "NOT HASHED"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp
                        )

                        if (state.integrityResult != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            val isMatch = state.integrityResult!!.isMatch
                            Text(
                                text = if (isMatch) "✓ Bitstream matches recorded acquisition hash." else "✗ INTEGRITY MISMATCH DETECTED",
                                color = if (isMatch) ForensicGreen else ForensicRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { viewModel.verifyIntegrity() },
                            colors = ButtonDefaults.buttonColors(containerColor = ForensicSurfaceVariant),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = ForensicPurple, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Re-Verify SHA-256 Byte Integrity", color = TextPrimary, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Geolocation Correlation Card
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
                            text = "GEOGRAPHIC METADATA & CRIME SCENE PROXIMITY",
                            style = MaterialTheme.typography.bodySmall,
                            color = ForensicCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        if (evidence.latitude != null && evidence.longitude != null) {
                            DetailRow("Embedded Latitude:", "${evidence.latitude}°")
                            DetailRow("Embedded Longitude:", "${evidence.longitude}°")
                            DetailRow("Altitude:", evidence.altitude?.let { "${it}m MSL" } ?: "Not Recorded")
                            analysis?.calculatedDistanceMeters?.let { dist ->
                                DetailRow("Geodesic Distance:", "${String.format("%.1f", dist)} meters")
                            }
                            state.investigation?.let { inv ->
                                DetailRow("Scene Threshold:", "${inv.radiusMeters.toInt()} meters radius")
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        val clip = ClipData.newPlainText("Coordinates", "${evidence.latitude}, ${evidence.longitude}")
                                        clipboard.setPrimaryClip(clip)
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Copy Coords", fontSize = 11.sp)
                                }

                                Button(
                                    onClick = {
                                        val lat = evidence.latitude ?: return@Button
                                        val lon = evidence.longitude ?: return@Button
                                        com.digitalalibi.chronologer.ui.common.MapLauncher.openCoordinates(
                                            context = context,
                                            latitude = lat,
                                            longitude = lon,
                                            label = "Evidence: ${evidence.displayName}"
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ForensicCyan),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Icon(Icons.Default.Map, contentDescription = null, tint = Color.Black, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("View On Map", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Text(
                                text = "No GPS coordinates embedded in image EXIF headers.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextTertiary
                            )
                        }
                    }
                }
            }

            // Temporal Analysis Card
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
                            text = "TEMPORAL ANALYSIS",
                            style = MaterialTheme.typography.bodySmall,
                            color = ForensicAmber,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        val tsStr = evidence.captureTimestamp?.let { dateFormat.format(Date(it)) } ?: "UNAVAILABLE"
                        DetailRow("Preferred Capture Time:", tsStr)
                        DetailRow("Timestamp Source:", evidence.captureTimestampSource.label)

                        state.investigation?.let { inv ->
                            val inWindow = evidence.captureTimestamp != null && evidence.captureTimestamp in inv.incidentStart..inv.incidentEnd
                            DetailRow("Window Evaluation:", if (inWindow) "MATCH (Within incident bounds)" else "OUTSIDE INCIDENT WINDOW")
                        }

                        if (evidence.alternateTimestamps.isNotBlank() && evidence.alternateTimestamps != "{}") {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Alternative Timestamp Candidates: ${evidence.alternateTimestamps}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextTertiary,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }

            // Hardware & Technical Metadata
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
                            text = "DEVICE & CAMERA METADATA",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextTertiary,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        DetailRow("Camera Manufacturer:", evidence.cameraMake ?: "Not specified")
                        DetailRow("Camera Model:", evidence.cameraModel ?: "Not specified")
                        DetailRow("Dimensions:", "${evidence.imageWidth} × ${evidence.imageHeight} px")
                        DetailRow("Software / Firmware:", evidence.software ?: "Not specified")
                        DetailRow("MIME Type:", evidence.mimeType)
                        DetailRow("File Size:", "${evidence.fileSizeBytes / 1024} KB")
                    }
                }
            }

            // Forensic Disclaimer
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ForensicSurfaceVariant),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "EVIDENTIARY DISCLAIMER",
                            style = MaterialTheme.typography.bodySmall,
                            color = ForensicAmber,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "A photo capture timestamp or GPS coordinate alone cannot conclusively prove who possessed the device, who took the photo, or physical suspect presence. Metadata correlation is an investigative lead.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(text = value, style = MaterialTheme.typography.bodySmall, color = TextPrimary, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Medium)
    }
}
