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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Emerald = Color(0xFF0B4A3B)
private val DeepGreen = Color(0xFF062F28)
private val Gold = Color(0xFFD9B76E)
private val Cream = Color(0xFFFAF6EC)

private data class JuzStart(val number: Int, val chapter: Int, val verse: Int)

private val juzStarts = listOf(
    JuzStart(1,1,1), JuzStart(2,2,142), JuzStart(3,2,253), JuzStart(4,3,93),
    JuzStart(5,4,24), JuzStart(6,4,148), JuzStart(7,5,82), JuzStart(8,6,111),
    JuzStart(9,7,88), JuzStart(10,8,41), JuzStart(11,9,93), JuzStart(12,11,6),
    JuzStart(13,12,53), JuzStart(14,15,1), JuzStart(15,17,1), JuzStart(16,18,75),
    JuzStart(17,21,1), JuzStart(18,23,1), JuzStart(19,25,21), JuzStart(20,27,56),
    JuzStart(21,29,46), JuzStart(22,33,31), JuzStart(23,36,28), JuzStart(24,39,32),
    JuzStart(25,41,47), JuzStart(26,46,1), JuzStart(27,51,31), JuzStart(28,58,1),
    JuzStart(29,67,1), JuzStart(30,78,1)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { QuranPakApp() }
    }
}

@Composable
private fun QuranPakApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val repository = remember { runCatching { QuranRepository(context) }.getOrNull() }
    val prefs = remember { context.getSharedPreferences("quran_pak", android.content.Context.MODE_PRIVATE) }
    var selectedTab by remember { mutableStateOf("Surahs") }
    var darkMode by remember { mutableStateOf(prefs.getBoolean("dark_mode", true)) }
    var lastRead by remember { mutableStateOf(prefs.getString("last_read", "") ?: "") }
    var selectedSurah by remember { mutableStateOf<Surah?>(null) }
    var startVerse by remember { mutableIntStateOf(1) }
    var tasbeeh by remember { mutableIntStateOf(prefs.getInt("tasbeeh", 0)) }
    var textScale by remember { mutableFloatStateOf(prefs.getFloat("text_scale", 1f)) }
    var showUrdu by remember { mutableStateOf(true) }
    var showEnglish by remember { mutableStateOf(true) }
    var readerMode by remember { mutableStateOf("Arabic Mushaf") }
    val bookmarks = remember {
        mutableStateListOf<String>().apply {
            addAll(prefs.getStringSet("bookmarks", emptySet()) ?: emptySet())
        }
    }

    MaterialTheme(colorScheme = if (darkMode) darkColorScheme(
        primary = Gold, background = DeepGreen, surface = Emerald,
        onPrimary = DeepGreen, onBackground = Cream, onSurface = Cream
    ) else lightColorScheme(
        primary = Emerald, background = Cream, surface = Color.White,
        onPrimary = Color.White, onBackground = DeepGreen, onSurface = DeepGreen
    )) {
        Scaffold(containerColor = if (darkMode) DeepGreen else Cream, bottomBar = {
            if (selectedSurah == null) {
                NavigationBar(containerColor = if (darkMode) Emerald else Color.White) {
                    listOf(
                        Triple("Surahs", Icons.Outlined.MenuBook, "Surahs"),
                        Triple("Juz", Icons.Outlined.GridView, "Juz"),
                        Triple("Bookmarks", Icons.Outlined.BookmarkBorder, "Saved"),
                        Triple("Last read", Icons.Outlined.History, "Last read"),
                        Triple("Search", Icons.Outlined.Search, "Search"),
                        Triple("Tasbeeh", Icons.Outlined.TouchApp, "Tasbeeh"),
                        Triple("Settings", Icons.Outlined.Settings, "Settings")
                    ).forEach { (tab, navIcon, navLabel) ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            icon = { Icon(navIcon, contentDescription = navLabel) },
                            label = { Text(navLabel, fontSize = 10.sp, maxLines = 1) }
                        )
                    }
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Header(onHome = { selectedSurah = null })
                if (selectedSurah != null) {
                    val surah = selectedSurah!!
                    val verses = remember(surah.number, repository, startVerse) {
                        repository?.verses(surah.number).orEmpty().filter { it.verse >= startVerse }
                    }
                    ReaderScreen(
                        surah = surah,
                        verses = verses,
                        startVerse = startVerse,
                        textScale = textScale,
                        showUrdu = showUrdu,
                        showEnglish = showEnglish,
                        readerMode = readerMode,
                        onReaderMode = { readerMode = it },
                        onScale = { textScale = it; prefs.edit().putFloat("text_scale", it).apply() },
                        onUrdu = { showUrdu = it },
                        onEnglish = { showEnglish = it },
                        bookmarks = bookmarks,
                        onBookmark = { key ->
                            if (bookmarks.contains(key)) bookmarks.remove(key) else bookmarks.add(key)
                            prefs.edit().putStringSet("bookmarks", bookmarks.toSet()).apply()
                        },
                        onBack = { selectedSurah = null },
                        onReadPosition = { chapter, verse ->
                            lastRead = "${chapter}:${verse}"
                            prefs.edit().putString("last_read", lastRead).apply()
                        }
                    )
                } else {
                    when (selectedTab) {
                        "Surahs" -> SurahList { surah -> startVerse = 1; selectedSurah = surah; lastRead = "${surah.number}:1"; prefs.edit().putString("last_read", lastRead).apply() }
                        "Juz" -> JuzList { juz ->
                            val surah = surahs.first { it.number == juz.chapter }
                            startVerse = juz.verse
                            selectedSurah = surah
                            lastRead = "${juz.chapter}:${juz.verse}"
                            prefs.edit().putString("last_read", lastRead).apply()
                        }
                        "Bookmarks" -> BookmarkList(bookmarks, repository) { chapter, verse ->
                            selectedSurah = surahs.first { it.number == chapter }
                            startVerse = verse
                            lastRead = "${chapter}:${verse}"
                            prefs.edit().putString("last_read", lastRead).apply()
                        }
                        "Last read" -> LastReadScreen(lastRead) { chapter, verse -> selectedSurah = surahs.first { it.number == chapter }; startVerse = verse }
                        "Search" -> SearchScreen(repository) { chapter, verse -> selectedSurah = surahs.first { it.number == chapter }; startVerse = verse; lastRead = "${chapter}:${verse}"; prefs.edit().putString("last_read", lastRead).apply() }
                        "Settings" -> SettingsScreen(darkMode, onDarkMode = { darkMode = it; prefs.edit().putBoolean("dark_mode", it).apply() })
                        else -> TasbeehScreen(tasbeeh, onTap = {
                            tasbeeh++
                            prefs.edit().putInt("tasbeeh", tasbeeh).apply()
                        }, onReset = {
                            tasbeeh = 0
                            prefs.edit().putInt("tasbeeh", 0).apply()
                        })
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(onHome: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(Emerald).clickable { onHome() }.padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("﷽", color = Gold, fontSize = 30.sp)
        Text("QURAN PAK", color = Cream, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("BY H.A.R. TECHNOLOGIES", color = Gold, fontSize = 10.sp, letterSpacing = 2.sp)
    }
}

@Composable
private fun SurahList(onSelect: (Surah) -> Unit) {
    var query by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search Surah by name or number") }, singleLine = true
        )
        Spacer(Modifier.height(12.dp))
        Text("THE NOBLE QURAN · 114 SURAHS", color = Gold, fontWeight = FontWeight.SemiBold)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(surahs.filter {
                it.transliteration.contains(query, true) ||
                    it.translation.contains(query, true) || it.number.toString() == query
            }) { surah ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Emerald),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().clickable { onSelect(surah) }
                ) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(surah.number.toString(), color = Gold, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(surah.transliteration, color = Cream, fontWeight = FontWeight.SemiBold)
                            Text(surah.translation, color = Cream.copy(alpha = .75f), fontSize = 12.sp)
                            Text("${surah.ayahs} verses", color = Cream.copy(alpha = .65f), fontSize = 12.sp)
                        }
                        Text(surah.name, color = Gold, fontSize = 22.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun JuzList(onSelect: (JuzStart) -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(juzStarts) { juz ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Emerald),
                modifier = Modifier.fillMaxWidth().clickable { onSelect(juz) }
            ) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Juz ${juz.number}", color = Cream, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    Text("Surah ${juz.chapter} · Ayah ${juz.verse}", color = Gold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun ReaderScreen(
    surah: Surah,
    verses: List<AyahText>,
    startVerse: Int,
    textScale: Float,
    showUrdu: Boolean,
    showEnglish: Boolean,
    readerMode: String,
    onReaderMode: (String) -> Unit,
    onScale: (Float) -> Unit,
    onUrdu: (Boolean) -> Unit,
    onEnglish: (Boolean) -> Unit,
    bookmarks: List<String>,
    onBookmark: (String) -> Unit,
    onBack: () -> Unit,
    onReadPosition: (Int, Int) -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("‹ Surahs", color = Gold, modifier = Modifier.clickable { onBack() })
            Spacer(Modifier.weight(1f))
            Text(surah.transliteration, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Arabic size", color = MaterialTheme.colorScheme.onBackground, fontSize = 12.sp)
            Slider(value = textScale, onValueChange = onScale, valueRange = .8f..1.8f, modifier = Modifier.weight(1f))
        }
        Row(Modifier.padding(horizontal = 16.dp)) {
            FilterChip(selected = showUrdu, onClick = { onUrdu(!showUrdu) }, label = { Text("Urdu") })
            Spacer(Modifier.width(8.dp))
            FilterChip(selected = showEnglish, onClick = { onEnglish(!showEnglish) }, label = { Text("English") })
        }
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)) {
            listOf("Arabic Mushaf", "Ayah + Tarjama").forEachIndexed { index, mode ->
                SegmentedButton(
                    selected = readerMode == mode,
                    onClick = { onReaderMode(mode) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = 2),
                    label = { Text(mode, fontSize = 12.sp) }
                )
            }
        }
        if (verses.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Quran data is not bundled in this build yet.", color = Gold)
            }
        } else {
            if (readerMode == "Arabic Mushaf") {
                val pages = remember(verses) { verses.chunked(16) }
                var pageIndex by remember(surah.number, startVerse) { mutableIntStateOf(0) }
                val page = pages.getOrNull(pageIndex).orEmpty()
                Column(Modifier.fillMaxSize().padding(horizontal = 10.dp)) {
                    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("ARABIC MUSHAF · 16 LINES", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("Page " + (pageIndex + 1) + " / " + pages.size, color = Gold, fontSize = 11.sp)
                    }
                    Card(Modifier.weight(1f).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFFBF7ED)), shape = RoundedCornerShape(8.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Gold)) {
                        Column(Modifier.fillMaxSize().padding(horizontal = 9.dp, vertical = 5.dp), verticalArrangement = Arrangement.SpaceEvenly) {
                            page.forEachIndexed { index, ayah ->
                                Text(ayah.arabic, color = Color(0xFF151A16), fontSize = (19f * textScale).sp, lineHeight = (25f * textScale).sp, textAlign = TextAlign.Justify, modifier = Modifier.fillMaxWidth().clickable { onReadPosition(ayah.chapter, ayah.verse) })
                                if (index < page.lastIndex) HorizontalDivider(color = Gold.copy(alpha = .35f), thickness = .5.dp)
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(onClick = { pageIndex = (pageIndex - 1).coerceAtLeast(0) }, enabled = pageIndex > 0) { Text("Previous") }
                        TextButton(onClick = { pageIndex = (pageIndex + 1).coerceAtMost((pages.size - 1).coerceAtLeast(0)) }, enabled = pageIndex < pages.lastIndex) { Text("Next", color = Gold) }
                    }
                }
            } else {
            LazyColumn(Modifier.fillMaxSize().padding(horizontal = 14.dp)) {
                items(verses) { ayah ->
                    val key = "${ayah.chapter}:${ayah.verse}"
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Emerald),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Ayah ${ayah.verse}", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.weight(1f))
                                Text(
                                    if (bookmarks.contains(key)) "★ Saved" else "☆ Save",
                                    color = Gold,
                                    modifier = Modifier.clickable { onBookmark(key) }
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                ayah.arabic,
                                color = Cream,
                                fontSize = (27f * textScale).sp,
                                lineHeight = (48f * textScale).sp,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (showUrdu && ayah.urdu.isNotBlank()) {
                                Spacer(Modifier.height(10.dp))
                                Text(ayah.urdu, color = Cream, fontSize = 16.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                            }
                            if (showEnglish && ayah.english.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(ayah.english, color = Cream.copy(alpha = .8f), fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun BookmarkList(
    bookmarks: List<String>,
    repository: QuranRepository?,
    onSelect: (Int, Int) -> Unit
) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
        items(bookmarks.toList()) { key ->
            val parts = key.split(":")
            val chapter = parts.getOrNull(0)?.toIntOrNull() ?: 1
            val verse = parts.getOrNull(1)?.toIntOrNull() ?: 1
            val surah = surahs.firstOrNull { it.number == chapter }
            Card(
                colors = CardDefaults.cardColors(containerColor = Emerald),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onSelect(chapter, verse) }
            ) {
                Text("${surah?.transliteration ?: "Surah $chapter"} · Ayah $verse", color = Cream, modifier = Modifier.padding(16.dp))
            }
        }
        if (bookmarks.isEmpty()) item { Text("No bookmarks saved yet.", color = Cream) }
    }
}

@Composable
private fun TasbeehScreen(count: Int, onTap: () -> Unit, onReset: () -> Unit) {
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("DIGITAL TASBEEH", color = Gold, fontWeight = FontWeight.Bold)
        Text(count.toString(), color = MaterialTheme.colorScheme.onBackground, fontSize = 64.sp, fontWeight = FontWeight.Light)
        Button(onClick = onTap, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = DeepGreen)) {
            Text("COUNT", fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = onReset) { Text("Reset counter", color = MaterialTheme.colorScheme.onBackground) }
    }
}

@Composable
private fun LastReadScreen(lastRead: String, onSelect: (Int, Int) -> Unit) {
    val parts = lastRead.split(":")
    val chapter = parts.getOrNull(0)?.toIntOrNull()
    val verse = parts.getOrNull(1)?.toIntOrNull()
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("CONTINUE READING", color = Gold, fontWeight = FontWeight.Bold)
        if (chapter != null && verse != null && chapter in 1..114 && verse > 0) {
            val name = surahs.first { it.number == chapter }.transliteration
            Text("Last position: ${name} · Ayah ${verse}", color = MaterialTheme.colorScheme.onBackground)
            Button(onClick = { onSelect(chapter, verse) }) { Text("Continue reading") }
        } else Text("Your reading position will appear here when you open a verse.", color = MaterialTheme.colorScheme.onBackground)
    }
}

@Composable
private fun SearchScreen(repository: QuranRepository?, onSelect: (Int, Int) -> Unit) {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf(emptyList<AyahText>()) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("SEARCH THE QURAN", color = Gold, fontWeight = FontWeight.Bold)
        OutlinedTextField(value = query, onValueChange = { query = it; results = repository?.search(it).orEmpty() }, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("Search Arabic, Urdu or English") })
        Text("${results.size} results", color = MaterialTheme.colorScheme.onBackground.copy(alpha = .7f), fontSize = 12.sp)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(results) { ayah ->
                Card(colors = CardDefaults.cardColors(containerColor = Emerald), modifier = Modifier.fillMaxWidth().clickable { onSelect(ayah.chapter, ayah.verse) }) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${surahs.first { it.number == ayah.chapter }.transliteration} · Ayah ${ayah.verse}", color = Gold)
                        Text(ayah.arabic, color = Cream, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                        if (ayah.urdu.isNotBlank()) Text(ayah.urdu, color = Cream)
                        if (ayah.english.isNotBlank()) Text(ayah.english, color = Cream.copy(alpha = .75f), fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(darkMode: Boolean, onDarkMode: (Boolean) -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("SETTINGS", color = Gold, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Dark appearance", color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.SemiBold)
                Text("Switch between emerald night mode and a light reading theme.", color = MaterialTheme.colorScheme.onBackground.copy(alpha = .7f), fontSize = 12.sp)
            }
            Switch(checked = darkMode, onCheckedChange = onDarkMode)
        }
        Text("Quran Pak by H.A.R. · Offline reading", color = Gold, fontSize = 12.sp)
    }
}