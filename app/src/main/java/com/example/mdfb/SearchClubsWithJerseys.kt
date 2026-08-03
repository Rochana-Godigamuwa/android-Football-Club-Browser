package com.example.mdfb

import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.example.mdfb.ui.theme.MDFBTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class SearchClubsWithJerseys : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MDFBTheme {
                SearchClubJerseysScreen()
            }
        }
    }
}

@Composable
fun SearchClubJerseysScreen() {
    var teamInfoDisplay by rememberSaveable { mutableStateOf("") }
    var searchText by rememberSaveable { mutableStateOf("") }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // TextField and Button are now within a Row for better alignment
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                label = { Text("Search") },
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                singleLine = true
            )

            Button(
                onClick = {
                    errorMessage = null
                    if (searchText.isBlank()) {
                        errorMessage = "Enter the club name"
                    } else {
                        scope.launch {
                            teamInfoDisplay = fetchTeams(searchText)
                            if (teamInfoDisplay.isBlank()) errorMessage = "No results found"
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Search")
            }
        }

        errorMessage?.let { message ->
            Text(
                message,
                color = Color.Red,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (teamInfoDisplay.isNotBlank()) {
            JerseyImagesAndText(teamInfoDisplay)
        }
    }
}

@Composable
fun JerseyImagesAndText(teamInfoDisplay: String) {
    val teams = teamInfoDisplay.lines().filter { it.isNotBlank() }

    LazyColumn(
        modifier = Modifier.fillMaxWidth()
    ) {
        items(teams.chunked(4)) { teamData ->
            if (teamData.size == 4) {
                val (teamId, clubName, leagueName, jerseyImageUrl) = teamData.map { it.substringAfter(":").trim() }
                JerseyImage(jerseyImageUrl)
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text("Club Name: $clubName", style = MaterialTheme.typography.titleMedium)
                    Text("Team ID: $teamId")
                    Text("League Name: $leagueName")
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                }
            }
        }
    }
}

@Composable
fun JerseyImage(jerseyImageUrl: String) {
    val jerseyBitmap = remember { mutableStateOf<ImageBitmap?>(null) }
    val isLoading = remember { mutableStateOf(true) }

    LaunchedEffect(jerseyImageUrl) {
        jerseyBitmap.value = getTheBitmapPicture(jerseyImageUrl)
        isLoading.value = false
    }

    when {
        jerseyBitmap.value != null -> Image(
            bitmap = jerseyBitmap.value!!,
            contentDescription = null,
            modifier = Modifier.padding(16.dp)
        )
        isLoading.value -> Text("Loading...", modifier = Modifier.padding(16.dp))
        else -> Text("No jersey image found", modifier = Modifier.padding(16.dp))
    }
}

// Network operations are moved to their own suspending functions
suspend fun getTheBitmapPicture(pictureUrl: String): ImageBitmap {
    return withContext(Dispatchers.IO) {
        try {
            URL(pictureUrl).openStream().use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
        } catch (e: IOException) {
            null
        }
    } ?: ImageBitmap(1, 1) // Return a blank ImageBitmap if unable to load the image
}

suspend fun fetchTeams(searchText: String): String {
    val encodedSearchText = withContext(Dispatchers.IO) {
        URLEncoder.encode(searchText, "UTF-8")
    }
    val englishUrlString = "https://www.thesportsdb.com/api/v1/json/3/search_all_teams.php?l=English%20Premier%20League"
    val spanishUrlString = "https://www.thesportsdb.com/api/v1/json/3/search_all_teams.php?s=Soccer&c=Spain"

    return listOf(englishUrlString, spanishUrlString).map { urlString ->
        fetchTeamsFromAPI(urlString, encodedSearchText)
    }.joinToString("\n\n")
}

suspend fun fetchTeamsFromAPI(urlString: String, searchText: String): String {
    return withContext(Dispatchers.IO) {
        (URL(urlString).openConnection() as HttpURLConnection).run {
            requestMethod = "GET"
            BufferedReader(InputStreamReader(inputStream)).use { reader ->
                reader.readText()
            }
        }
    }.let { response ->
        parseJSON(response, searchText)
    }
}

fun parseJSON(jsonResponse: String, searchText: String): String {
    val json = JSONObject(jsonResponse)
    return buildString {
        try {
            val teamsArray = json.getJSONArray("teams")
            for (i in 0 until teamsArray.length()) {
                teamsArray.getJSONObject(i).let { team ->
                    val teamName = team.getString("strTeam")
                    if (teamName.contains(searchText, ignoreCase = true)) {
                        append("Team ID: ${team.getString("idTeam")}\n")
                        append("Club Name: $teamName\n")
                        append("League Name: ${team.getString("strLeague")}\n")
                        append("Jersey Image: ${team.optString("strTeamJersey", "No image available")}\n\n")
                    }
                }
            }
        } catch (e: JSONException) {
            e.printStackTrace()
        }
    }
}
