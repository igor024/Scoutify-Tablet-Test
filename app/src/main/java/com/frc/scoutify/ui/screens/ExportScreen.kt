package com.frc.scoutify.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frc.scoutify.data.repository.ScoutifyRepository
import com.frc.scoutify.utils.DataExporter
import com.frc.scoutify.utils.QRCodeGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportScreen(
    repository: ScoutifyRepository,
    onNavigateBack: () -> Unit
) {
    val matches by repository.getAllMatchesWithData().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    var qrCodeBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isGenerating by remember { mutableStateOf(false) }
    var exportFormat by remember { mutableStateOf("JSON") }
    var selectedTeam by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val teams = remember(matches) {
        matches.map { it.match.teamNumberScouted }.distinct().sorted()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Export / QR Code") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Export Data",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Export Options",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text("Format")
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = exportFormat == "JSON",
                            onClick = { exportFormat = "JSON" },
                            label = { Text("JSON") }
                        )
                        FilterChip(
                            selected = exportFormat == "CSV",
                            onClick = { exportFormat = "CSV" },
                            label = { Text("CSV") }
                        )
                    }

                    Text("Filter by Team (Optional)")
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedTeam == null,
                            onClick = { selectedTeam = null },
                            label = { Text("All Teams") }
                        )
                    }

                    // Team selection chips
                    if (teams.isNotEmpty()) {
                        teams.chunked(3).forEach { teamRow ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                teamRow.forEach { team ->
                                    FilterChip(
                                        selected = selectedTeam == team,
                                        onClick = { selectedTeam = team },
                                        label = { Text("Team $team") }
                                    )
                                }
                            }
                        }
                    }

                    Divider()

                    val filteredMatches = remember(matches, selectedTeam) {
                        if (selectedTeam == null) matches
                        else matches.filter { it.match.teamNumberScouted == selectedTeam }
                    }

                    Text(
                        text = "${filteredMatches.size} matches will be exported",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Generate QR Code Button
            Button(
                onClick = {
                    if (matches.isEmpty()) {
                        errorMessage = "No data to export"
                        return@Button
                    }

                    isGenerating = true
                    errorMessage = null
                    scope.launch {
                        try {
                            val filteredMatches = if (selectedTeam == null) matches
                            else matches.filter { it.match.teamNumberScouted == selectedTeam }

                            val exportData = when (exportFormat) {
                                "CSV" -> DataExporter.exportToCsv(filteredMatches)
                                else -> DataExporter.exportToJson(filteredMatches)
                            }

                            // Check data size
                            if (exportData.length > 2000) {
                                withContext(Dispatchers.Main) {
                                    errorMessage = "Data too large for QR code (${exportData.length} chars). Try filtering by team or use fewer matches."
                                    isGenerating = false
                                }
                                return@launch
                            }

                            val bitmap = withContext(Dispatchers.IO) {
                                QRCodeGenerator.generateQRCode(exportData, 800)
                            }

                            withContext(Dispatchers.Main) {
                                qrCodeBitmap = bitmap
                                isGenerating = false
                            }
                        } catch (e: Exception) {
                            withContext(Dispatchers.Main) {
                                errorMessage = "Failed to generate QR code: ${e.message}"
                                isGenerating = false
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isGenerating && matches.isNotEmpty()
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(if (isGenerating) "Generating..." else "Generate QR Code")
            }

            // Error message
            if (errorMessage != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = errorMessage!!,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            // Display QR Code
            if (qrCodeBitmap != null) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "QR Code Generated",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Image(
                            bitmap = qrCodeBitmap!!.asImageBitmap(),
                            contentDescription = "QR Code",
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                        )

                        Text(
                            text = "Scan this QR code to import data on another device",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Info Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Export Tips",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Text(
                        text = "• QR codes work best with smaller datasets (< 50 matches)",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Text(
                        text = "• Filter by team to reduce QR code size",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Text(
                        text = "• JSON format is more compact than CSV",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Text(
                        text = "• For large datasets, consider exporting in chunks",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
