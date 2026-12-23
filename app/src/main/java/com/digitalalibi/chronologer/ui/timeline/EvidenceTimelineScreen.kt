package com.digitalalibi.chronologer.ui.timeline

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import com.digitalalibi.chronologer.data.local.entity.AnalysisResultEntity
import com.digitalalibi.chronologer.data.local.entity.EvidenceRecordEntity
import com.digitalalibi.chronologer.data.model.ForensicClassification
import com.digitalalibi.chronologer.theme.*
import com.digitalalibi.chronologer.ui.components.ForensicTopBar
import com.digitalalibi.chronologer.ui.components.ImageThumbnail
import com.digitalalibi.chronologer.ui.components.StatusBadge
import com.digitalalibi.chronologer.ui.components.TimestampSourceBadge
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EvidenceTimelineScreen(
    viewModel: EvidenceTimelineViewModel,
    onNavigateToDetail: (String) -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US) }

    Scaffold(
        topBar = {
            ForensicTopBar(
                title = "EVIDENCE TIMELINE",
                subtitle = "Chronological Forensics Log (${state.filteredEvidence.size} items)",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { viewModel.toggleFilterSheet(true) }) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Filter",
                            tint = if (state.selectedClassification != null || state.timeFilter != null || state.locationFilter != null) ForensicCyan else TextPrimary
                        )
                    }
                }
            )
        },
        containerColor = ForensicBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Search Input
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text("Search by filename or camera model...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextTertiary) },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextTertiary)
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ForensicCyan,
                    unfocusedBorderColor = ForensicCardBorder,
                    focusedContainerColor = ForensicSurface,
                    unfocusedContainerColor = ForensicSurface
                )
            )

            // Horizontal Filter Chips Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.selectedClassification == null,
                    onClick = { viewModel.setClassificationFilter(null) },
                    label = { Text("All (${state.allEvidence.size})", fontSize = 11.sp) }
                )
                FilterChip(
                    selected = state.selectedClassification == ForensicClassification.TIME_AND_LOCATION_MATCH,
                    onClick = {
                        val current = state.selectedClassification
                        viewModel.setClassificationFilter(if (current == ForensicClassification.TIME_AND_LOCATION_MATCH) null else ForensicClassification.TIME_AND_LOCATION_MATCH)
                    },
                    label = { Text("Dual Match", fontSize = 11.sp, color = ForensicRed) }
                )
                FilterChip(
                    selected = state.selectedClassification == ForensicClassification.TIME_MATCH,
                    onClick = {
                        val current = state.selectedClassification
                        viewModel.setClassificationFilter(if (current == ForensicClassification.TIME_MATCH) null else ForensicClassification.TIME_MATCH)
                    },
                    label = { Text("Time Match", fontSize = 11.sp, color = ForensicAmber) }
                )
                FilterChip(
                    selected = state.selectedClassification == ForensicClassification.LOCATION_MATCH,
                    onClick = {
                        val current = state.selectedClassification
                        viewModel.setClassificationFilter(if (current == ForensicClassification.LOCATION_MATCH) null else ForensicClassification.LOCATION_MATCH)
                    },
                    label = { Text("Location Match", fontSize = 11.sp, color = ForensicCyan) }
                )
                FilterChip(
                    selected = state.selectedClassification == ForensicClassification.INCOMPLETE_METADATA,
                    onClick = {
                        val current = state.selectedClassification
                        viewModel.setClassificationFilter(if (current == ForensicClassification.INCOMPLETE_METADATA) null else ForensicClassification.INCOMPLETE_METADATA)
                    },
                    label = { Text("Incomplete", fontSize = 11.sp) }
                )
            }

            // Timeline Items
            if (state.filteredEvidence.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.FilterAltOff,
                            contentDescription = null,
                            tint = TextTertiary,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No evidence items match the selected criteria.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedButton(onClick = { viewModel.resetFilters() }) {
                            Text("Reset All Filters")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.filteredEvidence, key = { it.first.evidenceId }) { (evidence, analysis) ->
                        TimelineEvidenceCard(
                            evidence = evidence,
                            analysis = analysis,
                            dateFormat = dateFormat,
                            onClick = { onNavigateToDetail(evidence.evidenceId) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }

        // Filter Bottom Sheet
        if (state.showFilterSheet) {
            ModalBottomSheet(
                onDismissRequest = { viewModel.toggleFilterSheet(false) },
                containerColor = ForensicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "TIMELINE SORTING & FILTERING",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )

                    Text(text = "Sort Order", style = MaterialTheme.typography.bodySmall, color = TextTertiary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TimelineSortOrder.values().forEach { order ->
                            FilterChip(
                                selected = state.sortOrder == order,
                                onClick = { viewModel.setSortOrder(order) },
                                label = { Text(order.label, fontSize = 11.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { viewModel.resetFilters() },
                        colors = ButtonDefaults.buttonColors(containerColor = ForensicSurfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Reset All Filters", color = TextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
fun TimelineEvidenceCard(
    evidence: EvidenceRecordEntity,
    analysis: AnalysisResultEntity?,
    dateFormat: SimpleDateFormat,
    onClick: () -> Unit
) {
    val classification = analysis?.classification ?: ForensicClassification.INCOMPLETE_METADATA

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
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
            verticalAlignment = Alignment.Top
        ) {
            ImageThumbnail(
                uriString = evidence.mediaUri,
                isSimulated = evidence.isSimulated,
                modifier = Modifier.size(72.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = evidence.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    if (evidence.sha256 != null) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "SHA-256 Hashed",
                            tint = ForensicPurple,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Capture timestamp & source
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val tsText = evidence.captureTimestamp?.let { dateFormat.format(Date(it)) } ?: "TIMESTAMP UNAVAILABLE"
                    Text(
                        text = tsText,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    TimestampSourceBadge(source = evidence.captureTimestampSource)
                }

                Spacer(modifier = Modifier.height(4.dp))

                // GPS Location & Distance
                if (evidence.latitude != null && evidence.longitude != null) {
                    val distStr = analysis?.calculatedDistanceMeters?.let { " (${String.format("%.1f", it)}m to scene)" } ?: ""
                    Text(
                        text = "GPS: ${String.format("%.4f", evidence.latitude)}, ${String.format("%.4f", evidence.longitude)}$distStr",
                        style = MaterialTheme.typography.bodySmall,
                        color = ForensicCyan,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                } else {
                    Text(
                        text = "GPS: Not Available in EXIF",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextTertiary,
                        fontSize = 10.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                StatusBadge(classification = classification)
            }
        }
    }
}
