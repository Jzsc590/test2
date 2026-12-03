package com.studyquiz.app

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel

sealed interface Screen {
    data object Home : Screen
    data object Quiz : Screen
    data object Results : Screen
}

data class Answered(val item: QuizItem, val chosenIndex: Int) {
    val correct get() = chosenIndex == item.correctIndex
}

class QuizViewModel(app: Application) : AndroidViewModel(app) {

    val bank: QuestionBank?
    val loadError: String?

    init {
        var loaded: QuestionBank? = null
        var error: String? = null
        try {
            val text = app.assets.open("questions.json").bufferedReader().use { it.readText() }
            loaded = parseQuestionBank(text)
        } catch (e: Exception) {
            error = e.message ?: e.toString()
        }
        bank = loaded
        loadError = error
    }

    var screen: Screen by mutableStateOf(Screen.Home)
        private set
    var shuffle by mutableStateOf(true)
    var quizTitle by mutableStateOf("")
        private set
    var items by mutableStateOf<List<QuizItem>>(emptyList())
        private set
    var index by mutableStateOf(0)
        private set
    var selected by mutableStateOf<Int?>(null)
        private set
    var answers by mutableStateOf<List<Answered>>(emptyList())
        private set

    // Remembered so "Retry missed" keeps the same shuffle setting.
    private var lastSections: List<Section> = emptyList()

    val current: QuizItem? get() = items.getOrNull(index)
    val score: Int get() = answers.count { it.correct }
    val missed: List<Answered> get() = answers.filterNot { it.correct }

    fun startAll() {
        val b = bank ?: return
        start("All sections", b.sections)
    }

    fun startSection(section: Section) = start(section.name, listOf(section))

    fun retryMissed() {
        val missedSections = missed.groupBy { it.item.section }.map { (name, list) ->
            Section(
                name = name,
                questions = list.map {
                    Question(it.item.question, it.item.choices, it.item.correctIndex, it.item.explanation)
                },
            )
        }
        start("Missed questions", missedSections)
    }

    private fun start(title: String, sections: List<Section>) {
        lastSections = sections
        quizTitle = title
        items = buildQuiz(sections, shuffle)
        index = 0
        selected = null
        answers = emptyList()
        screen = if (items.isEmpty()) Screen.Home else Screen.Quiz
    }

    fun restart() = start(quizTitle, lastSections)

    fun choose(choice: Int) {
        val item = current ?: return
        if (selected != null) return
        selected = choice
        answers = answers + Answered(item, choice)
    }

    fun next() {
        if (selected == null) return
        if (index + 1 < items.size) {
            index++
            selected = null
        } else {
            screen = Screen.Results
        }
    }

    fun goHome() {
        screen = Screen.Home
    }
}
