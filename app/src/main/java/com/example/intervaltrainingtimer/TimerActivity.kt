package com.example.intervaltrainingtimer

import android.content.Context
import android.os.Bundle
import android.os.CountDownTimer
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.media.MediaPlayer
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class TimerActivity : AppCompatActivity() {

    private lateinit var exerciseNameText: TextView
    private lateinit var timerText: TextView
    private lateinit var statusText: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var pauseResumeButton: Button
    private lateinit var stopButton: Button
    private lateinit var nextButton: Button

    private lateinit var exercises: ArrayList<ExerciseItem>
    private var setRepeats = 1
    private var currentSetIndex = 0
    private var currentExerciseIndex = 0
    private var currentRepetition = 0
    private var isResting = false
    private var isPaused = false

    private var countDownTimer: CountDownTimer? = null
    private var vibrator: Vibrator? = null
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_timer)

        initializeViews()
        getIntentData()
        setupVibrator()
        setupMediaPlayer()
        startWorkout()
    }

    private fun initializeViews() {
        exerciseNameText = findViewById(R.id.exerciseNameText)
        timerText = findViewById(R.id.timerText)
        statusText = findViewById(R.id.statusText)
        progressBar = findViewById(R.id.progressBar)
        pauseResumeButton = findViewById(R.id.pauseResumeButton)
        stopButton = findViewById(R.id.stopButton)
        nextButton = findViewById(R.id.nextButton)

        pauseResumeButton.setOnClickListener { togglePauseResume() }
        stopButton.setOnClickListener { stopWorkout() }
        nextButton.setOnClickListener { skipToNext() }
    }

    private fun getIntentData() {
        exercises = intent.getParcelableArrayListExtra("exercises") ?: arrayListOf()
        setRepeats = intent.getIntExtra("setRepeats", 1)
    }

    private fun setupVibrator() {
        vibrator = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    private fun setupMediaPlayer() {
        try {
            // RingtoneManager를 사용해서 기본 알림음 가져오기
            val notification = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION)
            mediaPlayer = MediaPlayer().apply {
                setDataSource(this@TimerActivity, notification)
                prepare()
            }
        } catch (e: Exception) {
            // 알림음 로드 실패시 null로 설정 (소리 없음)
            mediaPlayer = null
        }
    }

    private fun startWorkout() {
        if (exercises.isEmpty()) {
            finish()
            return
        }
        startCurrentExercise()
    }

    private fun startCurrentExercise() {
        if (currentSetIndex >= setRepeats) {
            workoutComplete()
            return
        }

        if (currentExerciseIndex >= exercises.size) {
            // 다음 세트로
            currentSetIndex++
            currentExerciseIndex = 0
            currentRepetition = 0
            startCurrentExercise()
            return
        }

        val currentExercise = exercises[currentExerciseIndex]

        if (currentRepetition >= currentExercise.repetitions) {
            // 다음 운동으로
            currentExerciseIndex++
            currentRepetition = 0
            startCurrentExercise()
            return
        }

        updateUI()

        val timeInSeconds = if (isResting) currentExercise.restTime else currentExercise.exerciseTime
        startTimer(timeInSeconds)
    }

    private fun startTimer(timeInSeconds: Int) {
        progressBar.max = timeInSeconds

        countDownTimer = object : CountDownTimer(timeInSeconds * 1000L, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val secondsLeft = (millisUntilFinished / 1000).toInt()
                timerText.text = formatTime(secondsLeft)
                progressBar.progress = timeInSeconds - secondsLeft

                // 마지막 3초에 진동
                if (secondsLeft <= 3 && secondsLeft > 0) {
                    vibrate()
                }
            }

            override fun onFinish() {
                timerText.text = "00:00"
                progressBar.progress = progressBar.max

                playSound()
                vibrate()

                if (isResting) {
                    // 휴식 완료, 다음 반복으로
                    currentRepetition++
                    isResting = false
                } else {
                    // 운동 완료, 휴식으로
                    isResting = true
                }

                startCurrentExercise()
            }
        }.start()
    }

    private fun updateUI() {
        val currentExercise = exercises[currentExerciseIndex]

        exerciseNameText.text = currentExercise.name

        statusText.text = if (isResting) {
            "휴식 중 - 세트 ${currentSetIndex + 1}/${setRepeats}, " +
                    "운동 ${currentExerciseIndex + 1}/${exercises.size}, " +
                    "반복 ${currentRepetition + 1}/${currentExercise.repetitions}"
        } else {
            "운동 중 - 세트 ${currentSetIndex + 1}/${setRepeats}, " +
                    "운동 ${currentExerciseIndex + 1}/${exercises.size}, " +
                    "반복 ${currentRepetition + 1}/${currentExercise.repetitions}"
        }

        // 배경색 변경
        val backgroundColor = if (isResting) {
            ContextCompat.getColor(this, android.R.color.holo_blue_light)
        } else {
            ContextCompat.getColor(this, android.R.color.holo_green_light)
        }
        findViewById<LinearLayout>(R.id.timerContainer).setBackgroundColor(backgroundColor)
    }

    private fun togglePauseResume() {
        if (isPaused) {
            pauseResumeButton.text = "일시정지"
            isPaused = false
            // 타이머 재시작 로직 (간단화)
        } else {
            countDownTimer?.cancel()
            pauseResumeButton.text = "재시작"
            isPaused = true
        }
    }

    private fun stopWorkout() {
        countDownTimer?.cancel()
        finish()
    }

    private fun skipToNext() {
        countDownTimer?.cancel()

        if (isResting) {
            currentRepetition++
            isResting = false
        } else {
            isResting = true
        }

        startCurrentExercise()
    }

    private fun workoutComplete() {
        countDownTimer?.cancel()

        Toast.makeText(this, "운동 완료! 수고하셨습니다!", Toast.LENGTH_LONG).show()

        // 운동 기록 저장
        saveWorkoutRecord()

        finish()
    }

    private fun saveWorkoutRecord() {
        val sharedPref = getSharedPreferences("workout_records", Context.MODE_PRIVATE)
        val editor = sharedPref.edit()

        val currentTime = System.currentTimeMillis()
        val recordKey = "workout_$currentTime"

        val totalTime = exercises.sumOf {
            (it.exerciseTime + it.restTime) * it.repetitions
        } * setRepeats

        val dateFormat = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())

        editor.putString(recordKey, "완료 시간: ${dateFormat.format(java.util.Date())}, 총 시간: ${totalTime}초")
        editor.apply()
    }

    private fun formatTime(seconds: Int): String {
        val minutes = seconds / 60
        val secs = seconds % 60
        return String.format("%02d:%02d", minutes, secs)
    }

    private fun vibrate() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(200)
        }
    }

    private fun playSound() {
        try {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) {
                    mp.stop()
                    mp.prepare()
                }
                mp.start()
            }
        } catch (e: Exception) {
            // 소리 재생 실패 시 진동으로 대체
            vibrate()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
        mediaPlayer?.release()
    }
}