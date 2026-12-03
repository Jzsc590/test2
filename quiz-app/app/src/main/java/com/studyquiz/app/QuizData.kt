package com.studyquiz.app

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * The question bank lives in app/src/main/assets/questions.json.
 *
 * "answer" is the 0-based index of the correct choice in "choices"
 * (0 = first choice, 1 = second, ...).
 */
@Serializable
data class QuestionBank(
    val title: String,
    val sections: List<Section>,
)

@Serializable
data class Section(
    val name: String,
    val questions: List<Question>,
)

@Serializable
data class Question(
    val question: String,
    val choices: List<String>,
    val answer: Int,
    val explanation: String = "",
)

/** A question ready to show: choices already in display order, tagged with its section. */
data class QuizItem(
    val section: String,
    val question: String,
    val choices: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

private val json = Json { ignoreUnknownKeys = true }

fun parseQuestionBank(text: String): QuestionBank {
    val bank = json.decodeFromString<QuestionBank>(text)
    bank.sections.forEach { section ->
        section.questions.forEachIndexed { i, q ->
            require(q.choices.size >= 2) {
                "\"${section.name}\" question ${i + 1} needs at least 2 choices"
            }
            require(q.answer in q.choices.indices) {
                "\"${section.name}\" question ${i + 1} has an answer index outside its choices"
            }
        }
    }
    return bank
}

/**
 * Turns questions into quiz items. When [shuffle] is on, both the question order
 * and the order of each question's choices are randomised.
 */
fun buildQuiz(
    sections: List<Section>,
    shuffle: Boolean,
    random: kotlin.random.Random = kotlin.random.Random.Default,
): List<QuizItem> {
    val items = sections.flatMap { section ->
        section.questions.map { q ->
            val order = q.choices.indices.toList().let { if (shuffle) it.shuffled(random) else it }
            QuizItem(
                section = section.name,
                question = q.question,
                choices = order.map { q.choices[it] },
                correctIndex = order.indexOf(q.answer),
                explanation = q.explanation,
            )
        }
    }
    return if (shuffle) items.shuffled(random) else items
}
