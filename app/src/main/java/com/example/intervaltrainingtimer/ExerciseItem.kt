package com.example.intervaltrainingtimer

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 운동 항목을 나타내는 데이터 클래스
 */
@Parcelize
data class ExerciseItem(
    var name: String = "운동",         // 운동 이름
    var exerciseTime: Int = 30,        // 운동 시간 (초)
    var restTime: Int = 10,            // 휴식 시간 (초)
    var repetitions: Int = 1           // 동작 반복 횟수 (1~5)
) : Parcelable

/**
 * 전체 운동 세트를 관리하는 데이터 클래스
 */
data class WorkoutSet(
    val exercises: MutableList<ExerciseItem> = mutableListOf(),
    var setRepetitions: Int = 1        // 세트 반복 횟수 (1~5)
) {
    /**
     * 총 운동 시간 계산 (초)
     */
    fun getTotalWorkoutTime(): Int {
        var totalTime = 0
        exercises.forEach { exercise ->
            totalTime += (exercise.exerciseTime + exercise.restTime) * exercise.repetitions
        }
        return totalTime * setRepetitions
    }

    /**
     * 총 운동 개수 계산
     */
    fun getTotalExerciseCount(): Int {
        var totalCount = 0
        exercises.forEach { exercise ->
            totalCount += exercise.repetitions
        }
        return totalCount * setRepetitions
    }

    /**
     * 예상 칼로리 소모량 계산 (간단한 추정)
     * 분당 5칼로리로 계산
     */
    fun getEstimatedCalories(): Int {
        val totalMinutes = getTotalWorkoutTime() / 60.0
        return (totalMinutes * 5).toInt()
    }

    /**
     * 운동 세트가 유효한지 검증
     */
    fun isValid(): Boolean {
        return exercises.isNotEmpty() &&
                exercises.all { it.exerciseTime > 0 && it.restTime >= 0 && it.repetitions > 0 } &&
                setRepetitions > 0
    }

    /**
     * 운동 세트 정보를 문자열로 반환
     */
    override fun toString(): String {
        return "WorkoutSet(exercises=${exercises.size}, setRepeats=$setRepetitions, totalTime=${getTotalWorkoutTime()}s)"
    }
}

/**
 * 운동 기록을 저장하는 데이터 클래스
 */
data class WorkoutRecord(
    val timestamp: Long = System.currentTimeMillis(),
    val workoutSet: WorkoutSet,
    val completedTime: Long,           // 실제 완료 시간 (밀리초)
    val isCompleted: Boolean = true    // 완주 여부
) {
    /**
     * 완료 날짜를 포맷된 문자열로 반환
     */
    fun getFormattedDate(): String {
        return java.text.SimpleDateFormat(
            "yyyy-MM-dd HH:mm",
            java.util.Locale.getDefault()
        ).format(java.util.Date(timestamp))
    }

    /**
     * 완료 시간을 분:초 형태로 반환
     */
    fun getFormattedDuration(): String {
        val totalSeconds = (completedTime / 1000).toInt()
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }
}