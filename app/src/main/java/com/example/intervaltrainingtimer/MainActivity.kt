package com.example.intervaltrainingtimer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var setRepeatSpinner: Spinner
    private lateinit var exerciseContainer: LinearLayout
    private lateinit var addExerciseButton: Button
    private lateinit var startTimerButton: Button
    private lateinit var saveButton: Button
    private lateinit var loadButton: Button

    private val exerciseList = mutableListOf<ExerciseItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initializeViews()
        setupSetRepeatSpinner()
        addInitialExercise()
        setupButtons()
    }

    private fun initializeViews() {
        setRepeatSpinner = findViewById(R.id.setRepeatSpinner)
        exerciseContainer = findViewById(R.id.exerciseContainer)
        addExerciseButton = findViewById(R.id.addExerciseButton)
        startTimerButton = findViewById(R.id.startTimerButton)
        saveButton = findViewById(R.id.saveButton)
        loadButton = findViewById(R.id.loadButton)
    }

    private fun setupSetRepeatSpinner() {
        val setRepeatOptions = arrayOf("1", "2", "3", "4", "5")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, setRepeatOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        setRepeatSpinner.adapter = adapter
    }

    private fun addInitialExercise() {
        addExercise()
    }

    private fun setupButtons() {
        addExerciseButton.setOnClickListener {
            addExercise()
        }

        startTimerButton.setOnClickListener {
            startTimer()
        }

        saveButton.setOnClickListener {
            saveWorkoutTemplate()
        }

        loadButton.setOnClickListener {
            loadWorkoutTemplate()
        }
    }

    private fun addExercise() {
        val exerciseView = createExerciseView(exerciseList.size + 1)
        exerciseContainer.addView(exerciseView)

        val exerciseItem = ExerciseItem()
        exerciseList.add(exerciseItem)
    }

    private fun createExerciseView(exerciseNumber: Int): View {
        val exerciseLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
        }

        // 운동 제목
        val titleText = TextView(this).apply {
            text = "운동 $exerciseNumber"
            textSize = 18f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        exerciseLayout.addView(titleText)

        // 운동 이름 입력
        val exerciseNameLayout = createInputLayout("운동 이름:", InputType.TYPE_CLASS_TEXT)
        val exerciseNameEdit = exerciseNameLayout.findViewById<EditText>(R.id.inputEditText)
        exerciseNameEdit.hint = "예: 팔굽혀펴기"
        exerciseLayout.addView(exerciseNameLayout)

        // 운동 시간 입력
        val exerciseTimeLayout = createInputLayout("운동 시간 (초):", InputType.TYPE_CLASS_NUMBER)
        val exerciseTimeEdit = exerciseTimeLayout.findViewById<EditText>(R.id.inputEditText)
        exerciseTimeEdit.hint = "예: 30"
        exerciseLayout.addView(exerciseTimeLayout)

        // 휴식 시간 입력
        val restTimeLayout = createInputLayout("휴식 시간 (초):", InputType.TYPE_CLASS_NUMBER)
        val restTimeEdit = restTimeLayout.findViewById<EditText>(R.id.inputEditText)
        restTimeEdit.hint = "예: 10"
        exerciseLayout.addView(restTimeLayout)

        // 반복 횟수 선택
        val repeatLayout = createSpinnerLayout("반복 횟수:")
        exerciseLayout.addView(repeatLayout)

        // 구분선
        val divider = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 2
            )
            setBackgroundColor(android.graphics.Color.LTGRAY)
        }
        exerciseLayout.addView(divider)

        return exerciseLayout
    }

    private fun createInputLayout(labelText: String, inputType: Int = InputType.TYPE_CLASS_NUMBER): LinearLayout {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setPadding(0, 8, 0, 8)
        }

        val label = TextView(this).apply {
            text = labelText
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 16f
        }

        val editText = EditText(this).apply {
            id = R.id.inputEditText
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            this.inputType = inputType
            if (inputType == InputType.TYPE_CLASS_NUMBER) {
                filters = arrayOf(InputFilter.LengthFilter(3)) // 최대 3자리
            }
        }

        layout.addView(label)
        layout.addView(editText)

        return layout
    }

    private fun createSpinnerLayout(labelText: String): LinearLayout {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setPadding(0, 8, 0, 16)
        }

        val label = TextView(this).apply {
            text = labelText
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 16f
        }

        val spinner = Spinner(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val repeatOptions = arrayOf("1", "2", "3", "4", "5")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, repeatOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        layout.addView(label)
        layout.addView(spinner)

        return layout
    }

    private fun startTimer() {
        if (!validateInputs()) {
            Toast.makeText(this, "모든 필드를 올바르게 입력해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        val exercises = collectExerciseData()
        val setRepeats = setRepeatSpinner.selectedItem.toString().toInt()

        val intent = Intent(this, TimerActivity::class.java).apply {
            putParcelableArrayListExtra("exercises", ArrayList(exercises))
            putExtra("setRepeats", setRepeats)
        }
        startActivity(intent)
    }

    private fun collectExerciseData(): List<ExerciseItem> {
        val exercises = mutableListOf<ExerciseItem>()

        for (i in 0 until exerciseContainer.childCount) {
            val exerciseView = exerciseContainer.getChildAt(i) as LinearLayout

            // 운동 이름
            val nameLayout = exerciseView.getChildAt(1) as LinearLayout
            val nameEdit = nameLayout.findViewById<EditText>(R.id.inputEditText)
            val name = nameEdit.text.toString().ifEmpty { "운동 ${i + 1}" }

            // 운동 시간
            val exerciseTimeLayout = exerciseView.getChildAt(2) as LinearLayout
            val exerciseTimeEdit = exerciseTimeLayout.findViewById<EditText>(R.id.inputEditText)
            val exerciseTime = exerciseTimeEdit.text.toString().toIntOrNull() ?: 30

            // 휴식 시간
            val restTimeLayout = exerciseView.getChildAt(3) as LinearLayout
            val restTimeEdit = restTimeLayout.findViewById<EditText>(R.id.inputEditText)
            val restTime = restTimeEdit.text.toString().toIntOrNull() ?: 10

            // 반복 횟수
            val repeatLayout = exerciseView.getChildAt(4) as LinearLayout
            val repeatSpinner = repeatLayout.getChildAt(1) as Spinner
            val repetitions = repeatSpinner.selectedItem.toString().toInt()

            exercises.add(ExerciseItem(name, exerciseTime, restTime, repetitions))
        }

        return exercises
    }

    private fun saveWorkoutTemplate() {
        val exercises = collectExerciseData()
        val setRepeats = setRepeatSpinner.selectedItem.toString().toInt()

        val sharedPref = getSharedPreferences("workout_templates", Context.MODE_PRIVATE)
        val editor = sharedPref.edit()

        // 간단한 저장 형식 (실제로는 JSON이나 Serialization 사용 권장)
        val templateData = buildString {
            append("$setRepeats|")
            exercises.forEach { exercise ->
                append("${exercise.name},${exercise.exerciseTime},${exercise.restTime},${exercise.repetitions};")
            }
        }

        editor.putString("current_template", templateData)
        editor.apply()

        Toast.makeText(this, "운동 템플릿이 저장되었습니다.", Toast.LENGTH_SHORT).show()
    }

    private fun loadWorkoutTemplate() {
        val sharedPref = getSharedPreferences("workout_templates", Context.MODE_PRIVATE)
        val templateData = sharedPref.getString("current_template", null)

        if (templateData == null) {
            Toast.makeText(this, "저장된 템플릿이 없습니다.", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val parts = templateData.split("|")
            val setRepeats = parts[0].toInt()
            val exerciseData = parts[1]

            // 기존 운동 목록 초기화
            exerciseContainer.removeAllViews()
            exerciseList.clear()

            // 세트 반복 횟수 설정
            setRepeatSpinner.setSelection(setRepeats - 1)

            // 운동들 복원
            if (exerciseData.isNotEmpty()) {
                val exercises = exerciseData.split(";").filter { it.isNotEmpty() }
                exercises.forEach { exerciseStr ->
                    val exerciseInfo = exerciseStr.split(",")
                    if (exerciseInfo.size == 4) {
                        addExercise()
                        val exerciseView = exerciseContainer.getChildAt(exerciseContainer.childCount - 1) as LinearLayout

                        // 데이터 설정
                        val nameEdit = (exerciseView.getChildAt(1) as LinearLayout).findViewById<EditText>(R.id.inputEditText)
                        val timeEdit = (exerciseView.getChildAt(2) as LinearLayout).findViewById<EditText>(R.id.inputEditText)
                        val restEdit = (exerciseView.getChildAt(3) as LinearLayout).findViewById<EditText>(R.id.inputEditText)
                        val repeatSpinner = (exerciseView.getChildAt(4) as LinearLayout).getChildAt(1) as Spinner

                        nameEdit.setText(exerciseInfo[0])
                        timeEdit.setText(exerciseInfo[1])
                        restEdit.setText(exerciseInfo[2])
                        repeatSpinner.setSelection(exerciseInfo[3].toInt() - 1)
                    }
                }
            }

            Toast.makeText(this, "운동 템플릿이 로드되었습니다.", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            Toast.makeText(this, "템플릿 로드 중 오류가 발생했습니다.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun validateInputs(): Boolean {
        for (i in 0 until exerciseContainer.childCount) {
            val exerciseView = exerciseContainer.getChildAt(i) as LinearLayout

            // 운동 시간 검증
            val exerciseTimeLayout = exerciseView.getChildAt(2) as LinearLayout
            val exerciseTimeEdit = exerciseTimeLayout.findViewById<EditText>(R.id.inputEditText)
            if (exerciseTimeEdit.text.toString().isEmpty() || exerciseTimeEdit.text.toString().toIntOrNull() == null) {
                return false
            }

            // 휴식 시간 검증
            val restTimeLayout = exerciseView.getChildAt(3) as LinearLayout
            val restTimeEdit = restTimeLayout.findViewById<EditText>(R.id.inputEditText)
            if (restTimeEdit.text.toString().isEmpty() || restTimeEdit.text.toString().toIntOrNull() == null) {
                return false
            }
        }
        return true
    }
}