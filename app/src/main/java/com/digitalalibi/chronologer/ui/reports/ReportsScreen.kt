package com.digitalalibi.chronologer.ui.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.digitalalibi.chronologer.data.local.entity.AuditEventEntity
import com.digitalalibi.chronologer.theme.*
import com.digitalalibi.chronologer.ui.components.ForensicTopBar
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ReportsScreen(
    viewModel: ReportsViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US) }

    LaunchedEffect(state.userMessage) {
        state.userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            ForensicTopBar(
                title = "FORENSIC REPORTS",
                subtitle = "Export Dossier & Chain of Custody",
                onBack = onBack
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

            // Target Case Info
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
                            text = "CASE SUBJECT",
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
                                text = "Ref: ${state.activeInvestigation!!.caseReference}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ForensicCyan,
                                fontFamily = FontFamily.Monospace
                            )
                        } else {
                            Text(
                                text = "No investigation selected.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ForensicAmber
                            )
                        }
                    }
                }
            }

            // Export Actions Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ForensicSurface),
                    shape = RoundedCornerShape(8.dp),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(ForensicCardBorder)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "DOSSIER GENERATION ENGINES",
                            style = MaterialTheme.typography.bodySmall,
                            color = ForensicCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // PDF Generator Button
                        Button(
                            onClick = {
                                viewModel.generatePdf { file ->
                                    viewModel.shareFile(file, "application/pdf")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ForensicCyan),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !state.isGeneratingPdf && state.activeInvestigation != null
                        ) {
                            if (state.isGeneratingPdf) {
                                CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Compiling PDF...", color = Color.Black)
                            } else {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Color.Black)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Generate & Share PDF Report", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // JSON Export Button
                        OutlinedButton(
                            onClick = {
                                viewModel.generateJson { file ->
                                    viewModel.shareFile(file, "application/json")
                                }
                            },
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !state.isGeneratingJson && state.activeInvestigation != null
                        ) {
                            if (state.isGeneratingJson) {
                                CircularProgressIndicator(color = ForensicCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Exporting JSON...")
                            } else {
                                Icon(Icons.Default.Code, contentDescription = null, tint = ForensicCyan)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Export Structured Forensic JSON", color = ForensicCyan)
                            }
                        }
                    }
                }
            }

            // Audit Trail / Chain of Custody Section
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "CHAIN OF CUSTODY AUDIT LOG",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextTertiary,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "${state.auditEvents.size} Events",
                        style = MaterialTheme.typography.bodySmall,
                        color = ForensicCyan,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            if (state.auditEvents.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = ForensicSurface)
                    ) {
                        Box(modifier = Modifier.padding(20.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = "No audit events logged yet for this case.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextTertiary
                            )
                        }
                    }
                }
            } else {
                items(state.auditEvents) { event ->
                    AuditEventCard(event = event, dateFormat = dateFormat)
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun AuditEventCard(event: AuditEventEntity, dateFormat: SimpleDateFormat) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ForensicSurface),
        shape = RoundedCornerShape(6.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(ForensicCardBorder)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = event.eventType.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = ForensicCyan,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
                Text(
                    text = dateFormat.format(Date(event.eventTimestamp)),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextTertiary,
                    fontSize = 10.sp
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = event.details,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                fontSize = 12.sp
            )
        }
    }
}
