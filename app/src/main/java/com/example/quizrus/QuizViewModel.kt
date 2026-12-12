package com.example.quizrus

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class Question(
    val wordTitle: String,      // Слово или словосочетание для карточки
    val options: List<String>,  // Варианты ударения
    val correctIndex: Int       // Индекс правильного варианта (с 0)
)

data class QuizUiState(
    val playerName: String = "",
    val nameError: Boolean = false,
    val currentQuestionIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val score: Int = 0,
    val questions: List<Question> = stressQuestions
) {
    val currentQuestion: Question?
        get() = questions.getOrNull(currentQuestionIndex)
}

class QuizViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    fun onNameChange(newName: String) {
        _uiState.update { state ->
            state.copy(
                playerName = newName,
                nameError = false
            )
        }
    }

    fun tryStartQuiz(): Boolean {
        val trimmed = _uiState.value.playerName.trim()
        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(nameError = true) }
            return false
        }
        _uiState.update {
            it.copy(
                playerName = trimmed,
                nameError = false,
                currentQuestionIndex = 0,
                selectedOptionIndex = null,
                score = 0
            )
        }
        return true
    }

    // Переключение выбранного варианта ударения
    fun selectOption(index: Int) {
        _uiState.update { it.copy(selectedOptionIndex = index) }
    }

    // Подтверждение ответа: возвращает true, если вопросы закончились
    fun submitAnswer(): Boolean {
        val state = _uiState.value
        val selected = state.selectedOptionIndex ?: return false
        val currentQ = state.currentQuestion ?: return true

        val isCorrect = selected == currentQ.correctIndex
        val newScore = if (isCorrect) state.score + 1 else state.score
        val nextIndex = state.currentQuestionIndex + 1
        val finished = nextIndex >= state.questions.size

        _uiState.update {
            it.copy(
                score = newScore,
                currentQuestionIndex = nextIndex,
                selectedOptionIndex = null
            )
        }
        return finished
    }
    fun restartQuiz() {
        _uiState.update {
            it.copy(
                playerName = "",
                nameError = false,
                currentQuestionIndex = 0,
                selectedOptionIndex = null,
                score = 0
            )
        }
    }
}

val stressQuestions = listOf(
    Question(
        wordTitle = "мизерный",
        options = listOf("мИзерный", "мизЕрный", "мизернЫй"),
        correctIndex = 1 // мизЕрный (допустимо мИзерный, но основной орфоэпический вариант — мизЕрный)
    ),
    Question(
        wordTitle = "жерло (вулкана)",
        options = listOf("жЕрло", "жерлО"),
        correctIndex = 1 // жерлО
    ),
    Question(
        wordTitle = "балую (ребёнка)",
        options = listOf("бАлую", "балУю", "балуЮ"),
        correctIndex = 1 // балУю
    ),
    Question(
        wordTitle = "фетиш",
        options = listOf("фЕтиш", "фетИш"),
        correctIndex = 1 // фетИш
    ),
    Question(
        wordTitle = "торты (много)",
        options = listOf("тОрты", "тортЫ"),
        correctIndex = 0 // тОрты — 5-й вопрос для закрепления
    )
)