package com.gustavo.crossfitai.util

import com.gustavo.crossfitai.BuildConfig

object Config {
    // La URL se lee desde local.properties (NO se sube a GitHub)
    val OLLAMA_BASE_URL = BuildConfig.OLLAMA_URL
    const val GENERATE_ENDPOINT = "/api/generate"
    const val MODEL_NAME = "llama3.2:1b"

    // Timeout largo porque corre en CPU (puede tardar 10-30 seg)
    const val TIMEOUT_SECONDS = 60L
}