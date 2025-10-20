// In app/src/main/java/com/example/moviematchmaker/ui/screens/MainScreen.kt

package com.example.moviematchmaker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import com.example.moviematchmaker.viewmodel.RESULTS_PER_PAGE
import kotlin.math.ceil
import kotlin.math.min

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
                    TextButton(
                        onClick = { navController.navigate("about_screen") },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.Blue)
                    ) {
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
            OutlinedTextField(
                value = uiState.taste1,
                onValueChange = { matchmakerViewModel.updateTaste1(it) },
                label = { Text("Your Tastes (e.g. Sci-Fi)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.taste2,
                onValueChange = { matchmakerViewModel.updateTaste2(it) },
                label = { Text("Their Tastes (e.g. Comedy)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.language,
                onValueChange = { matchmakerViewModel.updateLanguage(it) },
                label = { Text("Language (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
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

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 250.dp),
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
                        uiState.allSuggestions.isEmpty() -> Text(
                            text = "Enter tastes above and tap 'Find Match' to get started!",
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                        else -> {
                            val startIndex = uiState.currentPageIndex * RESULTS_PER_PAGE
                            val endIndex = min(startIndex + RESULTS_PER_PAGE, uiState.allSuggestions.size)
                            val currentSuggestions = uiState.allSuggestions.subList(startIndex, endIndex)
                            val totalPages = ceil(uiState.allSuggestions.size.toDouble() / RESULTS_PER_PAGE).toInt()

                            Column(modifier = Modifier.fillMaxWidth()) {
                                currentSuggestions.forEachIndexed { index, movie ->
                                    Column {
                                        Text(
                                            text = movie.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = Color(0xFF388E3C)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = movie.reason,
                                            color = Color.Black
                                        )
                                    }
                                    if (index < currentSuggestions.size - 1) {
                                        Divider(modifier = Modifier.padding(vertical = 12.dp))
                                    }
                                }

                                Spacer(Modifier.weight(1f))

                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    IconButton(
                                        onClick = { matchmakerViewModel.previousPage() },
                                        enabled = uiState.currentPageIndex > 0
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous Page")
                                    }
                                    Text(
                                        text = "Page ${uiState.currentPageIndex + 1} of $totalPages",
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                    IconButton(
                                        onClick = { matchmakerViewModel.nextPage() },
                                        enabled = (uiState.currentPageIndex + 1) * RESULTS_PER_PAGE < uiState.allSuggestions.size
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next Page")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            val isOnLastPage = (uiState.currentPageIndex + 1) * RESULTS_PER_PAGE >= uiState.allSuggestions.size
            if (uiState.allSuggestions.isNotEmpty() && !uiState.isLoading && isOnLastPage) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { matchmakerViewModel.nextPage() },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Blue, contentColor = Color.White)
                ) {
                    Text("Load More Results")
                }
            }
        }
    }
}