package com.har.quranpak

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Emerald = Color(0xFF063B32)
private val DeepGreen = Color(0xFF032820)
private val Gold = Color(0xFFD6B36A)
private val Cream = Color(0xFFF6F1E5)

private data class Surah(val number: Int, val name: String, val english: String, val ayahs: Int)

private val surahs = listOf(
    Surah(1, "الفَاتِحَة", "Al-Fatihah", 7),
    Surah(2, "البَقَرَة", "Al-Baqarah", 286),
    Surah(3, "آل عِمْرَان", "Aal-e-Imran", 200),
    Surah(4, "النِّسَاء", "An-Nisa", 176),
    Surah(5, "المَائِدَة", "Al-Ma'idah", 120),
    Surah(6, "الأَنْعَام", "Al-An'am", 165),
    Surah(7, "الأَعْرَاف", "Al-A'raf", 206),
    Surah(8, "الأَنْفَال", "Al-Anfal", 75),
    Surah(9, "التَّوْبَة", "At-Tawbah", 129),
    Surah(10, "يُونُس", "Yunus", 109)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { QuranPakApp() }
    }
}

@Composable
private fun QuranPakApp() {
    var selectedTab by remember { mutableStateOf("Surahs") }
    var tasbeeh by remember { mutableIntStateOf(0) }
    var textScale by remember { mutableFloatStateOf(1f) }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Gold,
        background = DeepGreen,
        surface = Emerald,
        onPrimary = DeepGreen,
        onBackground = Cream,
        onSurface = Cream
    )) {
        Scaffold(containerColor = DeepGreen, bottomBar = {
            NavigationBar(containerColor = Emerald) {
                listOf("Surahs", "Juz", "Bookmarks", "Tasbeeh").forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = {},
                        label = { Text(tab, fontSize = 11.sp) }
                    )
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Column(
                    Modifier.fillMaxWidth().background(Emerald).padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("﷽", color = Gold, fontSize = 34.sp)
                    Text("QURAN PAK", color = Cream, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text("BY H.A.R. TECHNOLOGIES", color = Gold, fontSize = 10.sp, letterSpacing = 2.sp)
                }
                when (selectedTab) {
                    "Surahs" -> SurahList()
                    "Juz" -> JuzList()
                    "Bookmarks" -> Placeholder("Your saved bookmarks will appear here.")
                    else -> TasbeehScreen(tasbeeh) { tasbeeh++ }
                }
            }
        }
    }
}

@Composable
private fun SurahList() {
    var query by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search Surah") },
            singleLine = true
        )
        Spacer(Modifier.height(12.dp))
        Text("THE NOBLE QURAN", color = Gold, fontWeight = FontWeight.SemiBold)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(surahs.filter { it.english.contains(query, true) || it.number.toString() == query }) { surah ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Emerald),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(surah.number.toString(), color = Gold, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(surah.english, color = Cream, fontWeight = FontWeight.SemiBold)
                            Text("${surah.ayahs} verses", color = Cream.copy(alpha = .65f), fontSize = 12.sp)
                        }
                        Text(surah.name, color = Gold, fontSize = 22.sp)
                    }
                }
            }
        }
        Text("Preview catalogue only — verified full Quran data is not yet bundled.", color = Gold, fontSize = 11.sp)
    }
}

@Composable
private fun JuzList() {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items((1..30).toList()) { juz ->
            Card(colors = CardDefaults.cardColors(containerColor = Emerald)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Juz $juz", color = Cream, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    Text("Coming with verified Quran data", color = Gold, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun Placeholder(message: String) {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(message, color = Cream)
    }
}

@Composable
private fun TasbeehScreen(count: Int, onTap: () -> Unit) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("DIGITAL TASBEEH", color = Gold, fontWeight = FontWeight.Bold)
        Text(count.toString(), color = Cream, fontSize = 64.sp, fontWeight = FontWeight.Light)
        Button(onClick = onTap, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = DeepGreen)) {
            Text("COUNT", fontWeight = FontWeight.Bold)
        }
    }
}
