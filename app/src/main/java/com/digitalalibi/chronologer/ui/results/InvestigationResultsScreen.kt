package com.digitalalibi.chronologer.ui.results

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

@Composable
fun InvestigationResultsScreen(
    viewModel: InvestigationResultsViewModel,
    onNavigateToDetail: (String) -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            ForensicTopBar(
                title = "ANALYSIS RESULTS",
                subtitle = "Categorized Forensic Inferences",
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

            // Summary Card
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
                            text = "FORENSIC TRIAGE CLASSIFICATION SUMMARY",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextTertiary,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Examined Records: ${state.totalCount} items",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        CategoryStatRow("Dual Spatio-Temporal Match:", "${state.dualMatches.size}", ForensicRed)
                        CategoryStatRow("Temporal Match Only (Alibi Vector):", "${state.timeMatches.size}", ForensicAmber)
                        CategoryStatRow("Geographic Match Only (Prior Presence):", "${state.locationMatches.size}", ForensicCyan)
                        CategoryStatRow("Incomplete / Missing Metadata:", "${state.incompleteMetadata.size}", TextTertiary)
                        CategoryStatRow("Non-Matching Media:", "${state.noMatches.size}", TextSecondary)
                    }
                }
            }

            // Category 1: Dual Matches (Critical)
            if (state.dualMatches.isNotEmpty()) {
                item {
                    CategoryHeader(
                        title = "DUAL MATCHES — CRIME SCENE & WINDOW",
                        count = state.dualMatches.size,
                        color = ForensicRed,
                        explanation = "Photographs whose timestamp falls inside the incident window AND whose GPS coordinates are within the scene radius."
                    )
                }
                items(state.dualMatches) { (evidence, analysis) ->
                    ResultItemCard(evidence, analysis, onClick = { onNavigateToDetail(evidence.evidenceId) })
                }
            }

            // Category 2: Temporal Match Only (Alibi candidate)
            if (state.timeMatches.isNotEmpty()) {
                item {
                    CategoryHeader(
                        title = "TEMPORAL MATCH ONLY — POTENTIAL ALIBI",
                        count = state.timeMatches.size,
                        color = ForensicAmber,
                        explanation = "Captured during incident window, but GPS coordinates indicate distance away from the scene (or GPS is absent)."
                    )
                }
                items(state.timeMatches) { (evidence, analysis) ->
                    ResultItemCard(evidence, analysis, onClick = { onNavigateToDetail(evidence.evidenceId) })
                }
            }

            // Category 3: Location Match Only (Casing)
            if (state.locationMatches.isNotEmpty()) {
                item {
                    CategoryHeader(
                        title = "GEOGRAPHIC MATCH ONLY — PRE/POST PRESENCE",
                        count = state.locationMatches.size,
                        color = ForensicCyan,
                        explanation = "Captured within the scene radius, but at a different timestamp (e.g. earlier reconnaissance or subsequent visit)."
                    )
                }
                items(state.locationMatches) { (evidence, analysis) ->
                    ResultItemCard(evidence, analysis, onClick = { onNavigateToDetail(evidence.evidenceId) })
                }
            }

            // Category 4: Incomplete Metadata
            if (state.incompleteMetadata.isNotEmpty()) {
                item {
                    CategoryHeader(
                        title = "INCOMPLETE METADATA — INCONCLUSIVE",
                        count = state.incompleteMetadata.size,
                        color = TextTertiary,
                        explanation = "Missing capture timestamp, unreadable EXIF header, or GPS was stripped prior to acquisition."
                    )
                }
                items(state.incompleteMetadata) { (evidence, analysis) ->
                    ResultItemCard(evidence, analysis, onClick = { onNavigateToDetail(evidence.evidenceId) })
                }
            }

            // Legal & Methodology Conclusion
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ForensicSurfaceVariant),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "INVESTIGATIVE INFERENCE METHODOLOGY",
                            style = MaterialTheme.typography.bodySmall,
                            color = ForensicCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Forensic classification is strictly based on mathematically evaluating EXIF DateTime and GPS coordinates against the hypothesis window. A correlation suggests opportunity or absence of alibi, but requires corroboration with cell-tower dumps, CCTV, and physical witness statements.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun CategoryHeader(title: String, count: Int, color: Color, explanation: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
            Text(text = "($count)", style = MaterialTheme.typography.titleMedium, color = color, fontFamily = FontFamily.Monospace)
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = explanation, style = MaterialTheme.typography.bodySmall, color = TextTertiary, fontSize = 11.sp)
    }
}

@Composable
private fun CategoryStatRow(label: String, count: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(text = count, style = MaterialTheme.typography.bodySmall, color = color, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ResultItemCard(
    evidence: EvidenceRecordEntity,
    analysis: AnalysisResultEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = ForensicSurface),
        shape = RoundedCornerShape(6.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(ForensicCardBorder)
        )
    ) {
        Row(
            modifier = Modifier
                .padding(10.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ImageThumbnail(
                uriString = evidence.mediaUri,
                isSimulated = evidence.isSimulated,
                modifier = Modifier.size(50.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = evidence.displayName, style = MaterialTheme.typography.titleMedium, color = TextPrimary, maxLines = 1)
                Spacer(modifier = Modifier.height(2.dp))
                val dist = analysis.calculatedDistanceMeters?.let { " • ${String.format("%.1f", it)}m away" } ?: ""
                Text(
                    text = "${analysis.timeMatch.label}$dist",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextTertiary)
        }
    }
}
