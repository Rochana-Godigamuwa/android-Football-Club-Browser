package com.example.mdfb

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.example.mdfb.ui.theme.MDFBTheme
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.nio.charset.Charset


lateinit var db: AppDatabase
lateinit var leagueDao: LeagueDao

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = Room.databaseBuilder(
            this, AppDatabase::class.java, "testing1.db")
            .fallbackToDestructiveMigration()
            .build()
        leagueDao = db.leagueDao()

        setContent {
            MDFBTheme{
            val messageState = rememberSaveable { mutableStateOf("") }
            GUI(::addLeaguesToDB, messageState)
            }
        }
    }

    private fun addLeaguesToDB(messageState: MutableState<String>) {
        lifecycleScope.launch {
            try {
                val jsonString = loadJSONFromRaw()
                val jsonObject = JSONObject(jsonString)
                val jsonArray = jsonObject.getJSONArray("leagues")
                val leaguesList = mutableListOf<Leagues>()

                for (i in 0 until jsonArray.length()) {
                    val league = jsonArray.getJSONObject(i)
                    leaguesList.add(
                        Leagues(
                            idLeague = league.getString("idLeague"),
                            strLeague = league.getString("strLeague"),
                            strSport = league.getString("strSport"),
                            strLeagueAlternate = league.optString("strLeagueAlternate", "")
                        )
                    )
                }
                leagueDao.insertAll(leaguesList)
                messageState.value = "Leagues added to database successfully."
            } catch (e: Exception) {
                messageState.value = "Error adding leagues to database: ${e.message}"
                e.printStackTrace()
            }
        }
    }

    private fun loadJSONFromRaw(): String {
        val inputStream = resources.openRawResource(R.raw.football_leagues)
        return inputStream.use { stream ->
            val size = stream.available()
            val buffer = ByteArray(size)
            stream.read(buffer)
            String(buffer, Charset.forName("UTF-8"))
        }
    }
}

@Composable
fun GUI(onAddLeaguesClicked: (MutableState<String>) -> Unit, messageState: MutableState<String>) {
    val context = LocalContext.current  // Get the current context using LocalContext

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Button(
            onClick = { onAddLeaguesClicked(messageState) },
            modifier = Modifier
                .padding(16.dp) // Standard padding
                .fillMaxWidth(), // Same length centered buttons
            colors = ButtonDefaults.buttonColors(
                //Color(0xFF000000)
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text("Add Leagues to Database", fontSize = 20.sp, color = Color.White)
        }

        if (messageState.value.isNotEmpty()) {
            Text(
                messageState.value,
                modifier = Modifier.align(Alignment.CenterHorizontally),
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground
            ) // Standard font size
        }

        Button(
            onClick = {
                val intent = Intent(context, SearchClubsByLeagueActivity::class.java)
                context.startActivity(intent)
            },
            modifier = Modifier
                .padding(16.dp) // Standard padding
                .fillMaxWidth(), // Same length centered buttons
            colors = ButtonDefaults.buttonColors(
                //Color(0xFF000000)
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text("Search for Clubs By League", fontSize = 20.sp, color = Color.White)
        }

        Button(
            onClick = {
                val intent = Intent(context, SearchForClubs::class.java)
                context.startActivity(intent)
            },
            modifier = Modifier
                .padding(16.dp) // Standard padding
                .fillMaxWidth(), // Same length centered buttons
            colors = ButtonDefaults.buttonColors(
                //Color(0xFF000000)
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text("Search for Clubs", fontSize = 20.sp, color = Color.White)
        }

        Button(
            onClick = {
                val intent = Intent(context, SearchClubsWithJerseys::class.java)
                context.startActivity(intent)
            },
            modifier = Modifier
                .padding(16.dp) // Standard padding
                .fillMaxWidth(), // Same length centered buttons
            colors = ButtonDefaults.buttonColors(
                //Color(0xFF000000)
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text("Search Clubs for Jerseys", fontSize = 20.sp, color = Color.White)
        }
    }
}
