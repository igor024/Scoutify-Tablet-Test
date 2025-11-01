package com.frc.scoutify.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frc.scoutify.data.repository.ScoutifyRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamDetailsScreen(
    teamNumber: String,
    repository: ScoutifyRepository,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Long) -> Unit
) {
    val matches by repository.getMatchesByTeam(teamNumber).collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    var avgAutoScore by remember { mutableStateOf<Double?>(null) }
    var avgTeleopScore by remember { mutableStateOf<Double?>(null) }
    var avgRating by remember { mutableStateOf<Double?>(null) }

    LaunchedEffect(teamNumber) {
        scope.launch {
            avgAutoScore = repository.getAverageAutoScoreForTeam(teamNumber)
            avgTeleopScore = repository.getAverageTeleopScoreForTeam(teamNumber)
            avgRating = repository.getAverageRatingForTeam(teamNumber)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Team $teamNumber") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Team $teamNumber Analysis",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Statistics Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatisticCard(
                        title = "Matches",
                        value = matches.size.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatisticCard(
                        title = "Avg Rating",
                        value = avgRating?.let { String.format("%.1f", it) } ?: "-",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatisticCard(
                        title = "Avg Auto",
                        value = avgAutoScore?.let { String.format("%.1f", it) } ?: "-",
                        modifier = Modifier.weight(1f)
                    )
                    StatisticCard(
                        title = "Avg Teleop",
                        value = avgTeleopScore?.let { String.format("%.1f", it) } ?: "-",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Performance Summary
            if (matches.isNotEmpty()) {
                item {
                    Text(
                        text = "Performance Summary",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val matchesWithData = matches.mapNotNull { it.matchData?.let { data -> it to data } }

                            if (matchesWithData.isNotEmpty()) {
                                PerformanceRow(
                                    label = "Total Auto Goals",
                                    value = matchesWithData.sumOf { (_, data) ->
                                        data.autoHighGoals + data.autoMidGoals + data.autoLowGoals
                                    }.toString()
                                )

                                PerformanceRow(
                                    label = "Total Teleop Goals",
                                    value = matchesWithData.sumOf { (_, data) ->
                                        data.teleopHighGoals + data.teleopMidGoals + data.teleopLowGoals
                                    }.toString()
                                )

                                PerformanceRow(
                                    label = "Successful Climbs",
                                    value = matchesWithData.count { (_, data) ->
                                        data.endgameStatus in listOf("Climbed", "Harmony")
                                    }.toString()
                                )

                                PerformanceRow(
                                    label = "Breakdowns",
                                    value = matchesWithData.count { (_, data) ->
                                        data.brokeDown
                                    }.toString()
                                )
                            }
                        }
                    }
                }
            }

            // Match History
            item {
                Text(
                    text = "Match History",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (matches.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No match data available",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(matches) { matchWithData ->
                    TeamMatchCard(
                        matchWithData = matchWithData,
                        onClick = { onNavigateToEdit(matchWithData.match.matchId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatisticCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = title,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun PerformanceRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun TeamMatchCard(
    matchWithData: com.frc.scoutify.data.entities.MatchWithData,
    onClick: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()) }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Match ${matchWithData.match.matchNumber}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${matchWithData.match.allianceColor} Alliance",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = dateFormat.format(Date(matchWithData.match.timestamp)),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            matchWithData.matchData?.let { data ->
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "A: ${data.autoHighGoals + data.autoMidGoals + data.autoLowGoals}",
                        fontSize = 14.sp
                    )
                    Text(
                        text = "T: ${data.teleopHighGoals + data.teleopMidGoals + data.teleopLowGoals}",
                        fontSize = 14.sp
                    )
                    Text(
                        text = data.endgameStatus,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (data.overallRating > 0) {
                        Text(
                            text = "${"★".repeat(data.overallRating)}",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
