package com.example.myapplication.network

// This file contains the data models for parsing the JSON response from the Dictionary API.

// The main object in the JSON array response
data class WordInfo(
    val word: String,
    val phonetics: List<Phonetic>,
    val meanings: List<Meaning>
)

// Represents a phonetic spelling and its corresponding audio file
data class Phonetic(
    val text: String?,
    val audio: String?
)

// Represents a part of speech (noun, verb, etc.) and its definitions
data class Meaning(
    val partOfSpeech: String,
    val definitions: List<Definition>
)

// Represents a single definition, along with an example
data class Definition(
    val definition: String,
    val example: String?
)
