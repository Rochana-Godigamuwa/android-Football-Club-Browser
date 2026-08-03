package com.example.mdfb

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.mdfb.ui.theme.MDFBTheme
import androidx.compose.ui.graphics.asImageBitmap
import java.io.InputStream
import java.net.URL


class SearchForClubs : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MDFBTheme {
                SearchClubsScreen()

            }
        }
    }
}

@Composable
fun SearchClubsScreen() {
    var searchText by rememberSaveable { mutableStateOf("") }
    var searchResults by rememberSaveable { mutableStateOf<List<Club>>(emptyList()) }
    var showError by rememberSaveable { mutableStateOf(false) } // State to track if error should be shown
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.padding(16.dp)) {
        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            label = { Text("Enter Search Text") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                if (searchText.isNotEmpty()) { // Check if search text is not empty
                    scope.launch {
                        searchResults = searchClubsByNameOrLeague(db, searchText)
                        showError =// Reset error flag if results found
                                // Set error flag if no results found
                            searchResults.isEmpty()
                    }
                } else {
                    showError = true // Set error flag if search text is empty
                }
            }
        ) {
            Text("Search")
        }
        Spacer(modifier = Modifier.height(16.dp))
        if (showError && searchResults.isEmpty()) { // Show error message only if no results found and search text is not empty
            Text(
                text = if (searchText.isNotEmpty()) "No results found" else "Please enter a search keyword",
                color = Color.Red // Display error message in red color
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
        if (searchResults.isNotEmpty()) { // Only show results if there are any
            Text(
                "Search Results:",
                modifier = Modifier.padding(vertical = 8.dp)
            )
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                searchResults.forEach { club ->
                    var logoBitmap by remember { mutableStateOf<ImageBitmap?>(null) } // Change type to ImageBitmap

                    LaunchedEffect(key1 = club.teamLogo) {
                        logoBitmap = club.teamLogo?.let { loadImageFromUrl(it) }?.asImageBitmap() // Load and convert to ImageBitmap
                    }

                    if (logoBitmap != null) {
                        Image(
                            bitmap = logoBitmap!!,
                            contentDescription = "Club Logo",
                            modifier = Modifier.size(100.dp)
                        )
                    }else{
                        Text(text = "No Image Available")
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    Text(text = "Name: ${club.name}")
                    Text(text = "Team ID: ${club.idTeam}")
                    Text(text = "Founded Year: ${club.formedYear}")
                    Text(text = "League Name: ${club.league}")
                    Text(text = "League Stadium: ${club.stadium}")
                    Text(text = "League Location: ${club.stadiumLocation}")
                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }
    }
}

suspend fun searchClubsByNameOrLeague(db: AppDatabase, searchText: String): List<Club> {
    val searchString = "%$searchText%" // Search for partial matches
    return withContext(Dispatchers.IO) {
        db.clubDao().searchClubs(searchString)
    }
}

suspend fun loadImageFromUrl(url: String): Bitmap? {
    return withContext(Dispatchers.IO) {
        try {
            val inputStream: InputStream = URL(url).openStream()
            BitmapFactory.decodeStream(inputStream)
        } catch (e: Exception) {
            null
        }
    }
}