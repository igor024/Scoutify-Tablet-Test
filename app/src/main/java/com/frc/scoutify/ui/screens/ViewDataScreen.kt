package com.frc.scoutify.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frc.scoutify.data.entities.MatchWithData
import com.frc.scoutify.data.repository.ScoutifyRepository
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewDataScreen(
    repository: ScoutifyRepository,
    onNavigateBack: () -> Unit,
    onNavigateToTeamDetails: (String) -> Unit,
    onNavigateToEdit: (Long) -> Unit
) {
    val matches by repository.getAllMatchesWithData().collectAsState(initial = emptyList())
    var searchQuery by remember { mutableStateOf("") }

    val filteredMatches = remember(matches, searchQuery) {
        if (searchQuery.isBlank()) {
            matches
        } else {
            matches.filter {
                it.match.teamNumberScouted.contains(searchQuery, ignoreCase = true) ||
                        it.match.matchNumber.toString().contains(searchQuery)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("All Match Data") },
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
        ) {
            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("Search by team or match number...") },
                leadingIcon = { Icon(Icons.Default.Search, "Search") },
                singleLine = true
            )

            if (filteredMatches.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isBlank()) "No matches found" else "No results for \"$searchQuery\"",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                // Group by team number
                val groupedMatches = filteredMatches.groupBy { it.match.teamNumberScouted }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    groupedMatches.forEach { (teamNumber, teamMatches) ->
                        item {
                            TeamHeaderCard(
                                teamNumber = teamNumber,
                                matchCount = teamMatches.size,
                                onClick = { onNavigateToTeamDetails(teamNumber) }
                            )
                        }

                        items(teamMatches) { matchWithData ->
                            MatchListItem(
                                matchWithData = matchWithData,
                                onClick = { onNavigateToEdit(matchWithData.match.matchId) }
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TeamHeaderCard(
    teamNumber: String,
    matchCount: Int,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Team $teamNumber",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "$matchCount ${if (matchCount == 1) "match" else "matches"}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun MatchListItem(
    matchWithData: MatchWithData,
    onClick: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()) }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Match ${matchWithData.match.matchNumber}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    if (!matchWithData.match.isComplete) {
                        Badge { Text("Draft", fontSize = 10.sp) }
                    }
                }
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
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "Auto: ${data.autoHighGoals + data.autoMidGoals + data.autoLowGoals}",
                        fontSize = 12.sp
                    )
                    Text(
                        text = "Teleop: ${data.teleopHighGoals + data.teleopMidGoals + data.teleopLowGoals}",
                        fontSize = 12.sp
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
