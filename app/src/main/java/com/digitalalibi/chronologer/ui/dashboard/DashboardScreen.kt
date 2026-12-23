package com.digitalalibi.chronologer.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import com.digitalalibi.chronologer.data.model.ForensicClassification
import com.digitalalibi.chronologer.theme.*
import com.digitalalibi.chronologer.ui.components.ForensicTopBar
import com.digitalalibi.chronologer.ui.components.ImageThumbnail
import com.digitalalibi.chronologer.ui.components.MetricsTile
import com.digitalalibi.chronologer.ui.components.StatusBadge
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateToInvestigations: () -> Unit,
    onNavigateToScanner: () -> Unit,
    onNavigateToTimeline: () -> Unit,
    onNavigateToResults: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToDetail: (String) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US) }

    LaunchedEffect(state.userMessage) {
        state.userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            ForensicTopBar(
                title = "THE DIGITAL ALIBI",
                subtitle = "Crime Scene Chronologer // Forensics Workstation",
                actions = {
                    IconButton(onClick = onNavigateToInvestigations) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = "Investigations",
                            tint = TextPrimary
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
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

            // Active Investigation Header Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ForensicSurface),
                    shape = RoundedCornerShape(10.dp),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(ForensicCardBorder)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (state.activeInvestigation != null) ForensicGreen else ForensicAmber)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "ACTIVE INVESTIGATION",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextTertiary,
                                    letterSpacing = 1.sp
                                )
                            }
                            if (state.isDemoLoaded) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(ForensicAmberMuted)
                                        .border(1.dp, ForensicAmber, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "SIMULATED DATASET",
                                        color = ForensicAmber,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (state.activeInvestigation != null) {
                            val inv = state.activeInvestigation!!
                            Text(
                                text = inv.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Ref: ${inv.caseReference}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ForensicCyan,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Incident Window: ${dateFormat.format(Date(inv.incidentStart))} → ${dateFormat.format(Date(inv.incidentEnd))}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Scene: ${inv.crimeSceneLatitude}, ${inv.crimeSceneLongitude} (±${inv.radiusMeters.toInt()}m)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextTertiary,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = {
                                        com.digitalalibi.chronologer.ui.common.MapLauncher.openCoordinates(
                                            context,
                                            inv.crimeSceneLatitude,
                                            inv.crimeSceneLongitude,
                                            "Crime Scene: ${inv.title}"
                                        )
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    shape = RoundedCornerShape(4.dp),
                                    border = ButtonDefaults.outlinedButtonBorder.copy(
                                        brush = androidx.compose.ui.graphics.SolidColor(ForensicCyan)
                                    ),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Icon(Icons.Default.Place, contentDescription = null, tint = ForensicCyan, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Map", color = ForensicCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Text(
                                text = "No Investigation Selected",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Create a new case or load the simulated forensic reference dataset to begin analysis.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextTertiary
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = onNavigateToScanner,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = ForensicCyan),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Scan Gallery", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = { viewModel.loadDemoDataset() },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(6.dp),
                                border = ButtonDefaults.outlinedButtonBorder.copy(
                                    brush = androidx.compose.ui.graphics.SolidColor(ForensicAmber)
                                )
                            ) {
                                Icon(Icons.Default.Science, contentDescription = null, tint = ForensicAmber, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Load Demo", color = ForensicAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Forensic Metrics Grid (6 tiles)
            item {
                Text(
                    text = "CORRELATION TELEMETRY",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextTertiary,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    MetricsTile(
                        label = "Indexed Media",
                        value = "${state.totalEvidenceCount}",
                        accentColor = ForensicBlue,
                        icon = Icons.Default.Image,
                        modifier = Modifier.weight(1f)
                    )
                    MetricsTile(
                        label = "EXIF Timestamps",
                        value = "${state.withTimestampCount}",
                        accentColor = ForensicGreen,
                        icon = Icons.Default.Schedule,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    MetricsTile(
                        label = "GPS Geotagged",
                        value = "${state.withGpsCount}",
                        accentColor = ForensicCyan,
                        icon = Icons.Default.Place,
                        modifier = Modifier.weight(1f)
                    )
                    MetricsTile(
                        label = "Time Window Match",
                        value = "${state.timeMatchCount}",
                        accentColor = ForensicAmber,
                        icon = Icons.Default.DateRange,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    MetricsTile(
                        label = "Scene Proximity",
                        value = "${state.locationMatchCount}",
                        accentColor = ForensicPurple,
                        icon = Icons.Default.NearMe,
                        modifier = Modifier.weight(1f)
                    )
                    MetricsTile(
                        label = "Dual Alibi Match",
                        value = "${state.dualMatchCount}",
                        accentColor = ForensicRed,
                        icon = Icons.Default.Security,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Quick Access Nav Row
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onNavigateToTimeline,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Icon(Icons.Default.Timeline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Timeline", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = onNavigateToResults,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Icon(Icons.Default.Assessment, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Results", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = onNavigateToReports,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reports", fontSize = 12.sp)
                    }
                }
            }

            // Recent Evidence Findings
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "RECENT EVIDENCE FINDINGS",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextTertiary,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "View All (${state.totalEvidenceCount})",
                        color = ForensicCyan,
                        fontSize = 11.sp,
                        modifier = Modifier.clickable { onNavigateToTimeline() }
                    )
                }
            }

            if (state.recentFindings.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = ForensicSurface)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No evidence indexed yet. Tap 'Scan Gallery' or 'Load Demo'.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextTertiary
                            )
                        }
                    }
                }
            } else {
                items(state.recentFindings.size) { index ->
                    val (evidence, analysis) = state.recentFindings[index]
                    val classification = analysis?.classification ?: ForensicClassification.INCOMPLETE_METADATA

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToDetail(evidence.evidenceId) },
                        colors = CardDefaults.cardColors(containerColor = ForensicSurface),
                        shape = RoundedCornerShape(8.dp),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = androidx.compose.ui.graphics.SolidColor(ForensicCardBorder)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ImageThumbnail(
                                uriString = evidence.mediaUri,
                                isSimulated = evidence.isSimulated,
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = evidence.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                val tsText = evidence.captureTimestamp?.let { dateFormat.format(Date(it)) } ?: "NO CAPTURE TIME"
                                Text(
                                    text = tsText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                StatusBadge(classification = classification)
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = TextTertiary
                            )
                        }
                    }
                }
            }

            // Forensic Disclaimer Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ForensicSurfaceVariant),
                    shape = RoundedCornerShape(6.dp),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(ForensicCardBorder)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = ForensicAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "FORENSIC LIMITATION NOTICE: Photographic EXIF correlation represents mathematical proximity to the configured query parameters. It does NOT establish physical custody, photographer identity, or criminal culpability.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            fontSize = 10.5.sp,
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
