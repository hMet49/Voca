package com.example.data.local

import android.content.Context
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@JsonClass(generateAdapter = true)
data class WordEntry(
    val english: String,
    val turkish: String,
)

@JsonClass(generateAdapter = true)
data class WordsSeedFile(
    val A1: List<WordEntry>,
    val A2: List<WordEntry>,
    val B1: List<WordEntry>,
) {
    fun entriesByLevel(): Map<String, List<WordEntry>> = mapOf(
        "A1" to A1,
        "A2" to A2,
        "B1" to B1,
    )
}

object WordsSeedLoader {
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(WordsSeedFile::class.java)

    fun load(context: Context): WordsSeedFile {
        val json = context.assets.open("words.json").bufferedReader().use { it.readText() }
        return adapter.fromJson(json)
            ?: error("words.json could not be parsed")
    }
}
