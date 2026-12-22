package com.har.quranpak

import android.content.Context
import org.json.JSONObject

internal data class AyahText(
    val chapter: Int,
    val verse: Int,
    val arabic: String,
    val urdu: String,
    val english: String
)

internal class QuranRepository(context: Context) {
    private val arabic = readAsset(context, "quran_uthmani.json")
    private val urdu = readAsset(context, "translation_urdu_junagarhi.json")
    private val english = readAsset(context, "translation_english_saheeh.json")

    fun verses(chapter: Int): List<AyahText> {
        val a = arabic.optJSONArray(chapter.toString()) ?: return emptyList()
        val u = urdu.optJSONArray(chapter.toString())
        val e = english.optJSONArray(chapter.toString())
        return (0 until a.length()).map { index ->
            val ar = a.getJSONObject(index)
            AyahText(
                chapter = chapter,
                verse = ar.getInt("verse"),
                arabic = ar.getString("text"),
                urdu = u?.optJSONObject(index)?.optString("text").orEmpty(),
                english = e?.optJSONObject(index)?.optString("text").orEmpty()
            )
        }
    }

    private fun readAsset(context: Context, name: String): JSONObject =
        context.assets.open(name).bufferedReader(Charsets.UTF_8).use {
            JSONObject(it.readText())
        }
}
