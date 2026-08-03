package com.example.mdfb

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.room.Room
import com.example.mdfb.ui.theme.MDFBTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class SearchClubsByLeagueActivity : ComponentActivity() {
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java, "testing1.db"
        ).build()

        setContent {
            MDFBTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    ClubSearchScreen(db)
                }
            }
        }
    }
}

@Composable
fun ClubSearchScreen(db: AppDatabase) {
    var clubDetails by rememberSaveable { mutableStateOf("") }
    var leagueName by rememberSaveable { mutableStateOf("") }
    var clubs by rememberSaveable { mutableStateOf<List<Club>?>(null) } // Nullable list
    var errorMessage by rememberSaveable { mutableStateOf("") } // Error message state
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.padding(16.dp)) {
        OutlinedTextField(
            value = leagueName,
            onValueChange = { leagueName = it },
            label = { Text("Enter League Name") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = {
                    if (leagueName.isBlank()) { // Check if the text is blank
                        errorMessage = "Please enter a league name"

                    } else {
                        scope.launch {
                            val result = fetchClubDetails(leagueName) { fetchedClubs ->
                                clubs = fetchedClubs
                            }
                            if (result.isEmpty()) {
                                errorMessage = "No data found for the entered league."

                            } else {
                                clubDetails = result
                                errorMessage = ""
                            }
                        }

                    }
                }
            ) {
                Text("Retrieve Clubs")
            }
            Button(onClick = {
                scope.launch {
                    if (clubs != null) {
                        saveClubsToDatabase(db, clubs!!)
                    }
                }
            }) {
                Text("Save Clubs to Database")
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = errorMessage,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        if (clubDetails.isNotBlank()) {
            Text(
                "Results:",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = clubDetails,
                modifier = Modifier.verticalScroll(rememberScrollState()).weight(1f)
            )
        }
    }
}

suspend fun fetchClubDetails(leagueName: String, onClubFetched: (List<Club>) -> Unit): String {
    val url = URL("https://www.thesportsdb.com/api/v1/json/3/search_all_teams.php?l=$leagueName")
    val connection: HttpURLConnection = withContext(Dispatchers.IO) {
        url.openConnection() as HttpURLConnection
    }
    var clubDetails = ""
    val fetchedClubs = mutableListOf<Club>()

    withContext(Dispatchers.IO) {
        connection.run {
            requestMethod = "GET"
            inputStream.bufferedReader().use { reader ->
                val response = StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    response.append(line)
                }

                val json = JSONObject(response.toString())
                val teamsArray: JSONArray? = json.optJSONArray("teams")

                if (teamsArray != null) {
                    for (i in 0 until teamsArray.length()) {
                        val teamObject = teamsArray.getJSONObject(i)
                        val club = Club(
                            idTeam = teamObject.getString("idTeam"),
                            name = teamObject.getString("strTeam"),
                            shortName = teamObject.optString("strTeamShort"),
                            alternateNames = teamObject.optString("strAlternate"),
                            formedYear = teamObject.optString("intFormedYear"),
                            league = teamObject.optString("strLeague"),
                            stadium = teamObject.optString("strStadium"),
                            stadiumLocation = teamObject.optString("strStadiumLocation"),
                            stadiumCapacity = teamObject.optString("intStadiumCapacity"),
                            website = teamObject.optString("strWebsite"),
                            teamJersey = teamObject.optString("strTeamJersey"),
                            teamLogo = teamObject.optString("strTeamLogo")
                        )
                        fetchedClubs.add(club)
                        clubDetails += formatClubDetails(club) + "\n\n"  // Add formatted club details
                    }
                }
            }
        }
    }
    onClubFetched(fetchedClubs)
    return clubDetails
}

fun formatClubDetails(club: Club): String {
    return """
        idTeam: "${club.idTeam}",
        Name: "${club.name}",
        strTeamShort: "${club.shortName}",
        strAlternate: "${club.alternateNames}",
        intFormedYear: "${club.formedYear}",
        strLeague: "${club.league}",
        idLeague: "${club.league}",
        strStadium: "${club.stadium}",
        strStadiumLocation: "${club.stadiumLocation}",
        intStadiumCapacity: "${club.stadiumCapacity}",
        strWebsite: "${club.website}",
        strTeamJersey: "${club.teamJersey}",
        strTeamLogo: "${club.teamLogo}"
    """.trimIndent()
}

suspend fun saveClubsToDatabase(db: AppDatabase, clubs: List<Club>) {
    //db.clubDao().deleteAllClubs()  // Clear all existing clubs
    db.clubDao().insertAll(clubs)  // Insert new clubs
}
