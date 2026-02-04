package com.gustavo.crossfitai.data.repository

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.gustavo.crossfitai.data.model.Workout
import com.gustavo.crossfitai.data.model.Exercise
import com.gustavo.crossfitai.util.Config
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

class OllamaRepository {
    private val client = OkHttpClient.Builder()
        .connectTimeout(Config.TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(Config.TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    fun generateWorkout(
        equipamiento: List<String>,
        duracion: Int,
        tipo: String,
        nivel: String = "intermedio",  // Nuevo parámetro
        foco: String = "mixto",        // Nuevo parámetro: fuerza/cardio/mixto/movilidad
        onSuccess: (Workout) -> Unit,
        onError: (String) -> Unit
    ) {
        val prompt = buildPrompt(equipamiento, duracion, tipo, nivel, foco)

        val jsonBody = JsonObject().apply {
            addProperty("model", Config.MODEL_NAME)
            addProperty("prompt", prompt)
            addProperty("stream", false)
            addProperty("temperature", 0.7)  // Más creativo pero controlado
        }

        val request = Request.Builder()
            .url(Config.GENERATE_ENDPOINT)
            .post(jsonBody.toString().toRequestBody(jsonMediaType))
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                onError("Error de conexión: ${e.message}. ¿Ollama está corriendo? ¿Misma red WiFi?")
            }

            override fun onResponse(call: Call, response: Response) {
                if (!response.isSuccessful) {
                    onError("Error HTTP: ${response.code}")
                    return
                }

                response.body?.string()?.let { responseBody ->
                    try {
                        val jsonResponse = gson.fromJson(responseBody, JsonObject::class.java)
                        val rawText = jsonResponse.get("response").asString

                        val cleanJson = cleanAndExtractJson(rawText)
                        val workout = gson.fromJson(cleanJson, Workout::class.java)

                        // Validar que la rutina tenga sentido
                        if (validateWorkout(workout)) {
                            onSuccess(workout)
                        } else {
                            onError("La rutina generada está incompleta. Intentá de nuevo.")
                        }

                    } catch (e: Exception) {
                        onError("Error parseando JSON: ${e.message}")
                    }
                }
            }
        })
    }

    private fun buildPrompt(
        equipamiento: List<String>,
        duracion: Int,
        tipo: String,
        nivel: String,
        foco: String
    ): String {

        val equipoSimplificado = if (equipamiento.size > 3) {
            "equipamiento completo de gimnasio (${equipamiento.joinToString().take(50)}...)"
        } else {
            equipamiento.joinToString()
        }

        // ✅ MAPEO DE EMOJIS POR TIPO DE EJERCICIO
        val emojisGuia = """
        Emojis por grupo muscular:
        - Piernas/glúteos: 🦵
        - Pecho/empuje: 🏋️‍♂️
        - Espalda/jalón: 💪
        - Hombros: 🙆‍♂️
        - Core/abdomen: 🔥
        - Cardio/full body: ❤️
        - Movilidad/estiramiento: 🧘
        - Brazos: 💪
    """.trimIndent()

        return """
        Eres un coach profesional de CrossFit con 10 años de experiencia.
        
        REQUISITOS:
        - Tipo: $tipo | Duración: $duracion min | Nivel: $nivel | Foco: $foco
        - Equipamiento: $equipoSimplificado
        
        REGLAS:
        1. MÍNIMO 6 ejercicios, MÁXIMO 8
        2. Alternar grupos musculares
        3. Cada ejercicio debe incluir INSTRUCCIONES DETALLADAS paso a paso
        4. Incluir CONSEJOS DE SEGURIDAD (⚠️)
        5. Asignar el emoji correcto según el grupo muscular
        
        $emojisGuia
        
        FORMATO JSON - EJERCICIO DETALLADO:
        {
            "nombre": "Press de hombros con mancuernas",
            "repeticiones": "12 reps - descanso 30 seg",
            "escalado": "Sin peso o banda elástica",
            "emoji": "🙆‍♂️",
            "grupoMuscular": "hombros",
            "instrucciones": "1. De pie, pies a altura de hombros. 2. Mancuernas a altura de hombros, codos 90°. 3. Empujá hacia arriba extendiendo brazos. 4. Bajá controlado.",
            "consejos": "⚠️ No arques la espalda. Mantené el core apretado."
        }
        
        JSON COMPLETO REQUERIDO:
        {
            "tipo": "$tipo",
            "duracion_minutos": $duracion,
            "nivel": "$nivel",
            "foco": "$foco",
            "ejercicios": [ejercicio detallado 1, ejercicio detallado 2, ...],
            "equipamiento_necesario": ["..."],
            "calentamiento": ["..."],
            "descripcion": "...",
            "notas_coach": "..."
        }
        
        Responde SOLO con el JSON válido. Incluí MÍNIMO 6 ejercicios con instrucciones completas.
    """.trimIndent()
    }

    private fun cleanAndExtractJson(rawText: String): String {
        return rawText
            .replace("```json", "")
            .replace("```", "")
            .trim()
            .let { text ->
                val startIndex = text.indexOf('{')
                val endIndex = text.lastIndexOf('}')
                if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
                    text.substring(startIndex, endIndex + 1)
                } else {
                    text
                }
            }
    }

    private fun validateWorkout(workout: Workout): Boolean {
        return workout.ejercicios.size >= 6 &&
                workout.ejercicios.all { it.nombre.isNotBlank() && it.repeticiones.isNotBlank() } &&
                workout.duracion_minutos > 0
    }
}