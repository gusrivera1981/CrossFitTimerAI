package com.gustavo.crossfitai.ui

import android.media.ToneGenerator
import android.media.AudioManager
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.gustavo.crossfitai.R
import com.gustavo.crossfitai.data.model.Workout
import com.gustavo.crossfitai.data.model.Exercise

class TimerActivity : AppCompatActivity() {

    // Views del timer
    private lateinit var tvTimer: TextView
    private lateinit var tvRoundInfo: TextView
    private lateinit var cardTimer: CardView

    // Views del ejercicio (nuevos con instrucciones)
    private lateinit var tvEmoji: TextView
    private lateinit var tvExerciseName: TextView
    private lateinit var tvGrupoMuscular: TextView
    private lateinit var tvRepeticiones: TextView
    private lateinit var tvInstrucciones: TextView
    private lateinit var tvEscalado: TextView
    private lateinit var tvConsejos: TextView
    private lateinit var cardConsejos: CardView
    private lateinit var cardEjercicioActual: CardView

    // Botones de control
    private lateinit var btnPauseResume: Button
    private lateinit var btnSkip: Button
    private lateinit var btnStop: Button

    // Estado del timer
    private var countDownTimer: CountDownTimer? = null
    private var isPaused = false
    private var timeLeftInMillis: Long = 0
    private var isWorkPhase = true

    // Datos del workout
    private lateinit var workout: Workout
    private var currentExerciseIndex = 0
    private var currentRound = 1
    private var totalRounds = 1

    // Sonidos
    private lateinit var toneGenerator: ToneGenerator

    companion object {
        const val EXTRA_WORKOUT = "extra_workout"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_timer)

        // Obtener workout del intent
        workout = intent.getSerializableExtra(EXTRA_WORKOUT) as? Workout
            ?: run {
                finish()
                return
            }

        initViews()
        setupWorkout()
        startExercise()
    }

    private fun initViews() {
        // Timer
        tvTimer = findViewById(R.id.tvTimer)
        tvRoundInfo = findViewById(R.id.tvRoundInfo)
        cardTimer = findViewById(R.id.cardTimer)

        // Ejercicio con instrucciones (nuevos)
        tvEmoji = findViewById(R.id.tvEmoji)
        tvExerciseName = findViewById(R.id.tvExerciseName)
        tvGrupoMuscular = findViewById(R.id.tvGrupoMuscular)
        tvRepeticiones = findViewById(R.id.tvRepeticiones)
        tvInstrucciones = findViewById(R.id.tvInstrucciones)
        tvEscalado = findViewById(R.id.tvEscalado)
        tvConsejos = findViewById(R.id.tvConsejos)
        cardConsejos = findViewById(R.id.cardConsejos)
        cardEjercicioActual = findViewById(R.id.cardEjercicioActual)

        // Botones
        btnPauseResume = findViewById(R.id.btnPauseResume)
        btnSkip = findViewById(R.id.btnSkip)
        btnStop = findViewById(R.id.btnStop)

        // Sonidos
        toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, 100)

        // Listeners
        btnPauseResume.setOnClickListener { togglePauseResume() }
        btnSkip.setOnClickListener { skipExercise() }
        btnStop.setOnClickListener { finish() }

        // Mostrar card de ejercicio
        cardEjercicioActual.visibility = View.VISIBLE
    }

    private fun setupWorkout() {
        totalRounds = when (workout.tipo.lowercase()) {
            "amrap" -> 1
            "emom" -> workout.duracion_minutos
            "tabata" -> 8
            else -> 1
        }
    }

    private fun startExercise() {
        isWorkPhase = true

        if (currentExerciseIndex >= workout.ejercicios.size) {
            if (currentRound < totalRounds) {
                currentRound++
                currentExerciseIndex = 0
                playBeep(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 500)
            } else {
                finishWorkout()
                return
            }
        }

        val exercise = workout.ejercicios[currentExerciseIndex]

        // Mostrar info del ejercicio con instrucciones
        displayExercise(exercise)

        // Calcular tiempo
        val exerciseTimeMillis = when (workout.tipo.lowercase()) {
            "amrap", "for time" -> 60000L
            "emom" -> 60000L
            "tabata" -> 20000L
            else -> 60000L
        }

        startTimer(exerciseTimeMillis, isWork = true)
    }

    private fun displayExercise(exercise: Exercise) {
        // Emoji y nombre
        tvEmoji.text = exercise.emoji ?: getEmojiForExercise(exercise.nombre)
        tvExerciseName.text = exercise.nombre
        tvGrupoMuscular.text = (exercise.grupoMuscular ?: "Ejercicio").uppercase()
        tvRoundInfo.text = "Ronda $currentRound de $totalRounds | Ejercicio ${currentExerciseIndex + 1} de ${workout.ejercicios.size}"

        // Repeticiones
        tvRepeticiones.text = exercise.repeticiones

        // Instrucciones paso a paso
        tvInstrucciones.text = exercise.instrucciones
            ?: "Realizá el ejercicio manteniendo buena técnica y control en todo momento."

        // Escalado (opcional)
        exercise.escalado?.let {
            tvEscalado.text = "↳ Escalado: $it"
            tvEscalado.visibility = View.VISIBLE
        } ?: run {
            tvEscalado.visibility = View.GONE
        }

        // Consejos de seguridad (opcional)
        exercise.consejos?.let {
            tvConsejos.text = it
            cardConsejos.visibility = View.VISIBLE
        } ?: run {
            cardConsejos.visibility = View.GONE
        }
    }

    // Emoji por defecto según el nombre del ejercicio
    private fun getEmojiForExercise(nombre: String): String {
        return when {
            nombre.contains("sentadilla", ignoreCase = true) -> "🦵"
            nombre.contains("press", ignoreCase = true) -> "🙆‍♂️"
            nombre.contains("remo", ignoreCase = true) -> "🚣"
            nombre.contains("burpee", ignoreCase = true) -> "❤️"
            nombre.contains("flexión", ignoreCase = true) || nombre.contains("push", ignoreCase = true) -> "💪"
            nombre.contains("plancha", ignoreCase = true) || nombre.contains("core", ignoreCase = true) -> "🔥"
            nombre.contains("peso muerto", ignoreCase = true) || nombre.contains("deadlift", ignoreCase = true) -> "🏋️‍♂️"
            nombre.contains("salt", ignoreCase = true) || nombre.contains("jump", ignoreCase = true) -> "⬆️"
            else -> "🏋️‍♂️"
        }
    }

    private fun startRest() {
        isWorkPhase = false

        // Mostrar pantalla de descanso
        tvEmoji.text = "😮‍💨"
        tvExerciseName.text = "DESCANSO"
        tvGrupoMuscular.text = "RECUPERACIÓN"
        tvRepeticiones.text = "Preparate para el siguiente ejercicio..."
        tvInstrucciones.text = "Aprovechá para respirar, hidratarte y mentalizarte para lo que viene."
        tvEscalado.visibility = View.GONE
        cardConsejos.visibility = View.GONE

        val restTimeMillis = when (workout.tipo.lowercase()) {
            "tabata" -> 10000L
            else -> 5000L
        }

        startTimer(restTimeMillis, isWork = false)
    }

    private fun startTimer(millisInFuture: Long, isWork: Boolean) {
        timeLeftInMillis = millisInFuture
        isPaused = false
        btnPauseResume.text = "PAUSAR"

        // Colores según fase
        if (isWork) {
            cardTimer.setCardBackgroundColor(resources.getColor(android.R.color.holo_green_dark, theme))
            playCountdownBeep()
        } else {
            cardTimer.setCardBackgroundColor(resources.getColor(android.R.color.holo_red_dark, theme))
            playBeep(ToneGenerator.TONE_CDMA_PIP, 300)
        }

        countDownTimer = object : CountDownTimer(millisInFuture, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                if (!isPaused) {
                    timeLeftInMillis = millisUntilFinished
                    updateTimerDisplay(millisUntilFinished)

                    // Beep en últimos 3 segundos (solo en trabajo)
                    if (isWork && millisUntilFinished <= 3000 && millisUntilFinished > 0) {
                        playBeep(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 200)
                    }
                }
            }

            override fun onFinish() {
                if (isWork) {
                    playBeep(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 1000)
                    startRest()
                } else {
                    currentExerciseIndex++
                    startExercise()
                }
            }
        }.start()
    }

    private fun updateTimerDisplay(millisUntilFinished: Long) {
        val minutes = (millisUntilFinished / 1000) / 60
        val seconds = (millisUntilFinished / 1000) % 60
        tvTimer.text = String.format("%02d:%02d", minutes, seconds)
    }

    private fun playCountdownBeep() {
        Thread {
            for (i in 3 downTo 1) {
                runOnUiThread { tvTimer.text = i.toString() }
                playBeep(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 300)
                Thread.sleep(1000)
            }
            runOnUiThread { tvTimer.text = "¡GO!" }
            playBeep(ToneGenerator.TONE_CDMA_ANSWER, 500)
            Thread.sleep(500)
        }.start()
    }

    private fun playBeep(toneType: Int, durationMs: Int) {
        toneGenerator.startTone(toneType, durationMs)
    }

    private fun togglePauseResume() {
        if (isPaused) {
            isPaused = false
            btnPauseResume.text = "PAUSAR"
            startTimer(timeLeftInMillis, isWorkPhase)
        } else {
            isPaused = true
            btnPauseResume.text = "REANUDAR"
            countDownTimer?.cancel()
        }
    }

    private fun skipExercise() {
        countDownTimer?.cancel()
        currentExerciseIndex++
        startExercise()
    }

    private fun finishWorkout() {
        countDownTimer?.cancel()

        // Pantalla de finalización
        tvEmoji.text = "🎉"
        tvExerciseName.text = "¡ENTRENAMIENTO COMPLETADO!"
        tvGrupoMuscular.text = "FELICITACIONES"
        tvRepeticiones.text = "Excelente trabajo, descansá y recuperate bien."
        tvInstrucciones.text = "Recordá hidratarte y hacer estiramientos suaves en los próximos 10 minutos."
        tvEscalado.visibility = View.GONE
        cardConsejos.visibility = View.GONE

        tvTimer.text = "¡DONE!"
        playBeep(ToneGenerator.TONE_CDMA_CALLDROP_LITE, 2000)

        btnPauseResume.visibility = View.GONE
        btnSkip.visibility = View.GONE
        btnStop.text = "VOLVER"
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
        toneGenerator.release()
    }
}