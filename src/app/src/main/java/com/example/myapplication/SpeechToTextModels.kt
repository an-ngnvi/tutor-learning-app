package com.example.myapplication

data class RecognitionRequest(
    val config: RecognitionConfig,
    val audio: RecognitionAudio
)

data class RecognitionConfig(
    val encoding: String,
    val sampleRateHertz: Int,
    val languageCode: String
)

data class RecognitionAudio(
    val content: String
)

data class RecognitionResponse(
    val results: List<SpeechRecognitionResult>?
)

data class SpeechRecognitionResult(
    val alternatives: List<SpeechRecognitionAlternative>?
)

data class SpeechRecognitionAlternative(
    val transcript: String,
    val confidence: Float
)
