package com.frc.scoutify.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frc.scoutify.data.entities.User
import com.frc.scoutify.ui.components.CounterControl
import com.frc.scoutify.ui.components.RatingBar
import com.frc.scoutify.ui.viewmodels.SaveState
import com.frc.scoutify.ui.viewmodels.ScoutingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoutingScreen(
    scoutingViewModel: ScoutingViewModel,
    currentUser: User?,
    matchId: Long? = null,
    onNavigateBack: () -> Unit
) {
    val formState by scoutingViewModel.scoutingState.collectAsState()
    val saveState by scoutingViewModel.saveState.collectAsState()
    var showSaveDialog by remember { mutableStateOf(false) }

    LaunchedEffect(matchId) {
        if (matchId != null && matchId > 0) {
            scoutingViewModel.loadMatch(matchId)
        } else {
            scoutingViewModel.resetForm()
        }
    }

    LaunchedEffect(saveState) {
        if (saveState is SaveState.Success) {
            showSaveDialog = false
            scoutingViewModel.resetSaveState()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (matchId == null) "New Scout Entry" else "Edit Entry") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showSaveDialog = true }) {
                        Icon(Icons.Default.Save, "Save")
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
            // Pre-Match Information
            SectionHeader("Pre-Match Information")

            OutlinedTextField(
                value = formState.matchNumber.let { if (it == 0) "" else it.toString() },
                onValueChange = {
                    scoutingViewModel.updateFormState { state ->
                        state.copy(matchNumber = it.toIntOrNull() ?: 0)
                    }
                },
                label = { Text("Match Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = formState.teamNumber,
                onValueChange = {
                    scoutingViewModel.updateFormState { state ->
                        state.copy(teamNumber = it)
                    }
                },
                label = { Text("Team Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            // Alliance Color Selection
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = formState.allianceColor == "Red",
                    onClick = {
                        scoutingViewModel.updateFormState { it.copy(allianceColor = "Red") }
                    },
                    label = { Text("Red Alliance") },
                    modifier = Modifier.weight(1f)
                )

                FilterChip(
                    selected = formState.allianceColor == "Blue",
                    onClick = {
                        scoutingViewModel.updateFormState { it.copy(allianceColor = "Blue") }
                    },
                    label = { Text("Blue Alliance") },
                    modifier = Modifier.weight(1f)
                )
            }

            // Starting Position
            Text("Starting Position", style = MaterialTheme.typography.bodyLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (pos in 1..4) {
                    FilterChip(
                        selected = formState.startingPosition == pos,
                        onClick = {
                            scoutingViewModel.updateFormState { it.copy(startingPosition = pos) }
                        },
                        label = { Text("Pos $pos") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            OutlinedTextField(
                value = formState.robotName,
                onValueChange = {
                    scoutingViewModel.updateFormState { state ->
                        state.copy(robotName = it)
                    }
                },
                label = { Text("Robot Name (Optional)") },
                modifier = Modifier.fillMaxWidth()
            )

            Divider()

            // Autonomous Period
            SectionHeader("Autonomous Period (15s)")

            CounterControl(
                label = "High Goals",
                value = formState.autoHighGoals,
                onIncrement = {
                    scoutingViewModel.updateFormState { it.copy(autoHighGoals = it.autoHighGoals + 1) }
                },
                onDecrement = {
                    scoutingViewModel.updateFormState { it.copy(autoHighGoals = it.autoHighGoals - 1) }
                }
            )

            CounterControl(
                label = "Mid Goals",
                value = formState.autoMidGoals,
                onIncrement = {
                    scoutingViewModel.updateFormState { it.copy(autoMidGoals = it.autoMidGoals + 1) }
                },
                onDecrement = {
                    scoutingViewModel.updateFormState { it.copy(autoMidGoals = it.autoMidGoals - 1) }
                }
            )

            CounterControl(
                label = "Low Goals",
                value = formState.autoLowGoals,
                onIncrement = {
                    scoutingViewModel.updateFormState { it.copy(autoLowGoals = it.autoLowGoals + 1) }
                },
                onDecrement = {
                    scoutingViewModel.updateFormState { it.copy(autoLowGoals = it.autoLowGoals - 1) }
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Mobility (Left Starting Zone)", style = MaterialTheme.typography.bodyLarge)
                Switch(
                    checked = formState.autoMobility,
                    onCheckedChange = {
                        scoutingViewModel.updateFormState { state -> state.copy(autoMobility = it) }
                    }
                )
            }

            OutlinedTextField(
                value = formState.autoNotes,
                onValueChange = {
                    scoutingViewModel.updateFormState { state ->
                        state.copy(autoNotes = it)
                    }
                },
                label = { Text("Auto Notes") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            Divider()

            // Teleoperated Period
            SectionHeader("Teleoperated Period")

            CounterControl(
                label = "High Goals",
                value = formState.teleopHighGoals,
                onIncrement = {
                    scoutingViewModel.updateFormState { it.copy(teleopHighGoals = it.teleopHighGoals + 1) }
                },
                onDecrement = {
                    scoutingViewModel.updateFormState { it.copy(teleopHighGoals = it.teleopHighGoals - 1) }
                }
            )

            CounterControl(
                label = "Mid Goals",
                value = formState.teleopMidGoals,
                onIncrement = {
                    scoutingViewModel.updateFormState { it.copy(teleopMidGoals = it.teleopMidGoals + 1) }
                },
                onDecrement = {
                    scoutingViewModel.updateFormState { it.copy(teleopMidGoals = it.teleopMidGoals - 1) }
                }
            )

            CounterControl(
                label = "Low Goals",
                value = formState.teleopLowGoals,
                onIncrement = {
                    scoutingViewModel.updateFormState { it.copy(teleopLowGoals = it.teleopLowGoals + 1) }
                },
                onDecrement = {
                    scoutingViewModel.updateFormState { it.copy(teleopLowGoals = it.teleopLowGoals - 1) }
                }
            )

            CounterControl(
                label = "Floor Pickups",
                value = formState.teleopFloorPickups,
                onIncrement = {
                    scoutingViewModel.updateFormState { it.copy(teleopFloorPickups = it.teleopFloorPickups + 1) }
                },
                onDecrement = {
                    scoutingViewModel.updateFormState { it.copy(teleopFloorPickups = it.teleopFloorPickups - 1) }
                }
            )

            CounterControl(
                label = "Human Player Pickups",
                value = formState.teleopHumanPlayerPickups,
                onIncrement = {
                    scoutingViewModel.updateFormState { it.copy(teleopHumanPlayerPickups = it.teleopHumanPlayerPickups + 1) }
                },
                onDecrement = {
                    scoutingViewModel.updateFormState { it.copy(teleopHumanPlayerPickups = it.teleopHumanPlayerPickups - 1) }
                }
            )

            RatingBar(
                label = "Defense Rating (0-5)",
                rating = formState.defenseRating,
                onRatingChange = {
                    scoutingViewModel.updateFormState { state -> state.copy(defenseRating = it) }
                }
            )

            RatingBar(
                label = "Was Defended Rating (0-5)",
                rating = formState.defendedRating,
                onRatingChange = {
                    scoutingViewModel.updateFormState { state -> state.copy(defendedRating = it) }
                }
            )

            Divider()

            // Endgame
            SectionHeader("Endgame")

            Text("Endgame Status", style = MaterialTheme.typography.bodyLarge)
            val endgameOptions = listOf("None", "Failed", "Parked", "Climbed", "Harmony")
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                endgameOptions.forEach { option ->
                    FilterChip(
                        selected = formState.endgameStatus == option,
                        onClick = {
                            scoutingViewModel.updateFormState { it.copy(endgameStatus = option) }
                        },
                        label = { Text(option) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            CounterControl(
                label = "Trap Scoring",
                value = formState.trapScoring,
                onIncrement = {
                    scoutingViewModel.updateFormState { it.copy(trapScoring = it.trapScoring + 1) }
                },
                onDecrement = {
                    scoutingViewModel.updateFormState { it.copy(trapScoring = it.trapScoring - 1) }
                }
            )

            Divider()

            // Post-Match
            SectionHeader("Post-Match")

            RatingBar(
                label = "Overall Robot Rating",
                rating = formState.overallRating,
                onRatingChange = {
                    scoutingViewModel.updateFormState { state -> state.copy(overallRating = it) }
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Broke Down", style = MaterialTheme.typography.bodyLarge)
                Switch(
                    checked = formState.brokeDown,
                    onCheckedChange = {
                        scoutingViewModel.updateFormState { state -> state.copy(brokeDown = it) }
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Disabled", style = MaterialTheme.typography.bodyLarge)
                Switch(
                    checked = formState.disabled,
                    onCheckedChange = {
                        scoutingViewModel.updateFormState { state -> state.copy(disabled = it) }
                    }
                )
            }

            CounterControl(
                label = "Fouls",
                value = formState.fouls,
                onIncrement = {
                    scoutingViewModel.updateFormState { it.copy(fouls = it.fouls + 1) }
                },
                onDecrement = {
                    scoutingViewModel.updateFormState { it.copy(fouls = it.fouls - 1) }
                }
            )

            CounterControl(
                label = "Tech Fouls",
                value = formState.techFouls,
                onIncrement = {
                    scoutingViewModel.updateFormState { it.copy(techFouls = it.techFouls + 1) }
                },
                onDecrement = {
                    scoutingViewModel.updateFormState { it.copy(techFouls = it.techFouls - 1) }
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Yellow Card", style = MaterialTheme.typography.bodyLarge)
                Switch(
                    checked = formState.yellowCard,
                    onCheckedChange = {
                        scoutingViewModel.updateFormState { state -> state.copy(yellowCard = it) }
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Red Card", style = MaterialTheme.typography.bodyLarge)
                Switch(
                    checked = formState.redCard,
                    onCheckedChange = {
                        scoutingViewModel.updateFormState { state -> state.copy(redCard = it) }
                    }
                )
            }

            OutlinedTextField(
                value = formState.notes,
                onValueChange = {
                    scoutingViewModel.updateFormState { state ->
                        state.copy(notes = it)
                    }
                },
                label = { Text("Additional Notes") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Save Dialog
    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Match Data") },
            text = { Text("Do you want to mark this match as complete or save as draft?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        currentUser?.let {
                            scoutingViewModel.saveMatch(it.userId, isComplete = true)
                        }
                    },
                    enabled = saveState !is SaveState.Saving
                ) {
                    Text("Complete")
                }
            },
            dismissButton = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(onClick = { showSaveDialog = false }) {
                        Text("Cancel")
                    }
                    TextButton(
                        onClick = {
                            currentUser?.let {
                                scoutingViewModel.saveMatch(it.userId, isComplete = false)
                            }
                        },
                        enabled = saveState !is SaveState.Saving
                    ) {
                        Text("Draft")
                    }
                }
            }
        )
    }

    // Error Snackbar
    if (saveState is SaveState.Error) {
        Snackbar(
            modifier = Modifier.padding(16.dp),
            action = {
                TextButton(onClick = { scoutingViewModel.resetSaveState() }) {
                    Text("Dismiss")
                }
            }
        ) {
            Text((saveState as SaveState.Error).message)
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}
