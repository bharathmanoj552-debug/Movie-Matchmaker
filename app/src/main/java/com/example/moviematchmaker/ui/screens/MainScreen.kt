// In app/src/main/java/com/example/moviematchmaker/ui/screens/MainScreen.kt

package com.example.moviematchmaker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.moviematchmaker.viewmodel.MatchmakerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    navController: NavController,
    matchmakerViewModel: MatchmakerViewModel = viewModel()
) {
    val uiState by matchmakerViewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Movie Matchmaker") },
                actions = {
                    TextButton(onClick = { navController.navigate("about_screen") }) {
                        Text("About Us")
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Default.Info, contentDescription = "About Us")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color.Black
                )
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ... (Text fields and Button remain the same) ...
            OutlinedTextField(
                value = uiState.taste1,
                onValueChange = { matchmakerViewModel.updateTaste1(it) },
                label = { Text("Your Tastes (e.g. Sci-Fi)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.taste2,
                onValueChange = { matchmakerViewModel.updateTaste2(it) },
                label = { Text("Their Tastes (e.g. Comedy)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { matchmakerViewModel.findMatch() },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Movie,
                    contentDescription = "Find Match Icon"
                )
                Spacer(Modifier.width(8.dp))
                Text("Find Match")
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- NEW UI LOGIC FOR DISPLAYING RESULTS ---
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 200.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        uiState.isLoading -> CircularProgressIndicator(color = Color(0xFF4CAF50))
                        uiState.error != null -> Text(
                            text = uiState.error!!,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        // If the suggestions list is empty, show the placeholder text
                        uiState.suggestions.isEmpty() -> Text(
                            text = "Enter tastes above and tap 'Find Match' to get started!",
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                        // Otherwise, create the list of movie boxes
                        else -> {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                uiState.suggestions.forEachIndexed { index, movie ->
                                    Column {
                                        Text(
                                            text = movie.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = Color(0xFF388E3C) // A darker green for text
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = movie.reason,
                                            color = Color.Black
                                        )
                                    }
                                    // Add a divider between movies, but not after the last one
                                    if (index < uiState.suggestions.size - 1) {
                                        Divider(modifier = Modifier.padding(vertical = 12.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}