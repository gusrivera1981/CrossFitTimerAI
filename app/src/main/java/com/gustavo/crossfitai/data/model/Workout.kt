package com.gustavo.crossfitai.data.model

import java.io.Serializable

data class Exercise(
    val nombre: String,
    val repeticiones: String,
    val escalado: String? = null,  // Alternativa más fácil
    val emoji: String? = null,           // 🏋️‍♂️ 🦵 ❤️
    val instrucciones: String? = null,   // Paso a paso
    val consejos: String? = null,        // ⚠️ Cuidados
    val grupoMuscular: String? = null    // piernas, pecho, espalda, etc.
) : Serializable

data class Workout(
    val tipo: String,
    val duracion_minutos: Int,
    val nivel: String? = null,           // principiante/intermedio/avanzado
    val foco: String? = null,            // fuerza/cardio/mixto/movilidad
    val ejercicios: List<Exercise>,
    val equipamiento_necesario: List<String>,
    val calentamiento: List<String>? = null,  // Ejercicios de calentamiento
    val descripcion: String? = null,
    val notas_coach: String? = null      // Consejos de técnica
) : Serializable