package com.gustavo.crossfitai.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.lifecycle.ViewModelProvider
import com.gustavo.crossfitai.R
import com.gustavo.crossfitai.data.model.Workout
import com.gustavo.crossfitai.ui.viewmodel.WorkoutViewModel

class MainActivity : AppCompatActivity() {
    private lateinit var viewModel: WorkoutViewModel

    // Inputs de configuración
    private lateinit var etEquipamiento: EditText
    private lateinit var etDuracion: EditText
    private lateinit var spinnerTipo: Spinner
    private lateinit var spinnerNivel: Spinner      // ✅ NUEVO
    private lateinit var spinnerFoco: Spinner       // ✅ NUEVO

    // Botones y estado
    private lateinit var btnGenerar: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var btnStartTimer: Button

    // Cards de resultado
    private lateinit var cardTipo: CardView
    private lateinit var cardTiempo: CardView
    private lateinit var cardEjercicios: CardView
    private lateinit var cardEquipamiento: CardView
    private lateinit var cardNotas: CardView        // ✅ NUEVO para notas del coach

    // TextViews
    private lateinit var tvTipo: TextView
    private lateinit var tvDuracion: TextView
    private lateinit var tvNivel: TextView          // ✅ NUEVO
    private lateinit var tvFoco: TextView           // ✅ NUEVO
    private lateinit var tvEjercicios: TextView
    private lateinit var tvEquipamiento: TextView
    private lateinit var tvNotasCoach: TextView     // ✅ NUEVO
    private lateinit var tvCalentamiento: TextView  // ✅ NUEVO

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewModel = ViewModelProvider(this)[WorkoutViewModel::class.java]

        initViews()
        setupSpinners()
        observeViewModel()

        btnGenerar.setOnClickListener {
            generateWorkout()
        }

        btnStartTimer.setOnClickListener {
            val workout = viewModel.workout.value
            if (workout != null) {
                val intent = Intent(this, TimerActivity::class.java).apply {
                    putExtra(TimerActivity.EXTRA_WORKOUT, workout)
                }
                startActivity(intent)
            } else {
                Toast.makeText(this, "Primero generá una rutina", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun initViews() {
        // Inputs
        etEquipamiento = findViewById(R.id.etEquipamiento)
        etDuracion = findViewById(R.id.etDuracion)
        spinnerTipo = findViewById(R.id.spinnerTipo)
        spinnerNivel = findViewById(R.id.spinnerNivel)      // ✅ NUEVO
        spinnerFoco = findViewById(R.id.spinnerFoco)        // ✅ NUEVO

        // Botones
        btnGenerar = findViewById(R.id.btnGenerar)
        progressBar = findViewById(R.id.progressBar)
        btnStartTimer = findViewById(R.id.btnStartTimer)

        // Cards
        cardTipo = findViewById(R.id.cardTipo)
        cardTiempo = findViewById(R.id.cardTiempo)
        cardEjercicios = findViewById(R.id.cardEjercicios)
        cardEquipamiento = findViewById(R.id.cardEquipamiento)
        cardNotas = findViewById(R.id.cardNotas)            // ✅ NUEVO

        // TextViews
        tvTipo = findViewById(R.id.tvTipo)
        tvDuracion = findViewById(R.id.tvDuracion)
        tvNivel = findViewById(R.id.tvNivel)                // ✅ NUEVO
        tvFoco = findViewById(R.id.tvFoco)                  // ✅ NUEVO
        tvEjercicios = findViewById(R.id.tvEjercicios)
        tvEquipamiento = findViewById(R.id.tvEquipamiento)
        tvNotasCoach = findViewById(R.id.tvNotasCoach)      // ✅ NUEVO
        tvCalentamiento = findViewById(R.id.tvCalentamiento) // ✅ NUEVO
    }

    private fun setupSpinners() {
        // Tipo de WOD
        val tipos = arrayOf("AMRAP", "EMOM", "For Time", "Tabata")
        spinnerTipo.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, tipos).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        // ✅ NUEVO: Nivel
        val niveles = arrayOf("Principiante", "Intermedio", "Avanzado")
        spinnerNivel.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, niveles).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        // ✅ NUEVO: Foco del entrenamiento
        val focos = arrayOf("Mixto", "Fuerza", "Cardio", "Movilidad")
        spinnerFoco.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, focos).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
    }

    private fun observeViewModel() {
        viewModel.loading.observe(this) { isLoading ->
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            btnGenerar.isEnabled = !isLoading
        }

        viewModel.workout.observe(this) { workout ->
            workout?.let { displayWorkout(it) }
        }

        viewModel.error.observe(this) { error ->
            if (error.isNotEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun generateWorkout() {
        val equipamientoText = etEquipamiento.text.toString()
        val equipo = if (equipamientoText.isEmpty())
            listOf("bodyweight")
        else
            equipamientoText.split(",").map { it.trim() }

        val duracion = etDuracion.text.toString().toIntOrNull() ?: 15
        val tipo = spinnerTipo.selectedItem.toString()
        val nivel = spinnerNivel.selectedItem.toString()    // ✅ NUEVO
        val foco = spinnerFoco.selectedItem.toString()      // ✅ NUEVO

        // ✅ NUEVO: Llamar con parámetros adicionales
        viewModel.generateWorkout(equipo, duracion, tipo, nivel, foco)
    }

    private fun displayWorkout(workout: Workout) {
        // Mostrar todas las cards
        cardTipo.visibility = View.VISIBLE
        cardTiempo.visibility = View.VISIBLE
        cardEjercicios.visibility = View.VISIBLE
        cardEquipamiento.visibility = View.VISIBLE
        cardNotas.visibility = View.VISIBLE                  // ✅ NUEVO
        btnStartTimer.visibility = View.VISIBLE

        // Info básica
        tvTipo.text = "${workout.tipo.uppercase()} - ${workout.nivel?.uppercase()}"
        tvDuracion.text = String.format("%02d:00", workout.duracion_minutos)
        tvNivel.text = "Nivel: ${workout.nivel ?: "Intermedio"}"
        tvFoco.text = "Foco: ${workout.foco ?: "Mixto"}"

        // Ejercicios con formato mejorado
        val ejerciciosText = workout.ejercicios.joinToString("\n\n") { ej ->
            val escalado = ej.escalado?.let { "\n   ↳ Escalado: $it" } ?: ""
            "• ${ej.nombre}\n   ${ej.repeticiones}$escalado"
        }
        tvEjercicios.text = ejerciciosText

        // Equipamiento
        tvEquipamiento.text = "Necesitas: ${workout.equipamiento_necesario.joinToString()}"

        // ✅ NUEVO: Calentamiento
        workout.calentamiento?.let { calentamiento ->
            tvCalentamiento.text = "Calentamiento:\n${calentamiento.joinToString("\n") { "• $it" }}"
            tvCalentamiento.visibility = View.VISIBLE
        }

        // ✅ NUEVO: Notas del coach
        workout.notas_coach?.let { notas ->
            tvNotasCoach.text = "💡 Coach: $notas"
            tvNotasCoach.visibility = View.VISIBLE
        } ?: run {
            tvNotasCoach.visibility = View.GONE
        }
    }
}