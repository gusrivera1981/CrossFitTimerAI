package com.gustavo.crossfitai.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.gustavo.crossfitai.data.model.Workout
import com.gustavo.crossfitai.data.repository.OllamaRepository

class WorkoutViewModel : ViewModel() {
    private val repository = OllamaRepository()

    private val _workout = MutableLiveData<Workout?>()
    val workout: LiveData<Workout?> = _workout

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    // ✅ NUEVO: Aceptar nivel y foco
    fun generateWorkout(
        equipamiento: List<String>,
        duracion: Int,
        tipo: String,
        nivel: String = "Intermedio",
        foco: String = "Mixto"
    ) {
        _loading.value = true
        _error.value = ""

        repository.generateWorkout(
            equipamiento = equipamiento,
            duracion = duracion,
            tipo = tipo,
            nivel = nivel,
            foco = foco,
            onSuccess = { wod ->
                _loading.postValue(false)
                _workout.postValue(wod)
            },
            onError = { errorMsg ->
                _loading.postValue(false)
                _error.postValue(errorMsg)
            }
        )
    }
}