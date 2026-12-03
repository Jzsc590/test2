package com.studyquiz.app

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import kotlin.random.Random

class QuizDataTest {

    private val bank = parseQuestionBank(File("src/main/assets/questions.json").readText())

    @Test
    fun questionBankParses() {
        assert(bank.sections.isNotEmpty())
    }

    @Test
    fun shuffledChoicesKeepTheRightAnswer() {
        repeat(50) { seed ->
            val items = buildQuiz(bank.sections, shuffle = true, random = Random(seed))
            assertEquals(bank.sections.sumOf { it.questions.size }, items.size)
            items.forEach { item ->
                val original = bank.sections.flatMap { it.questions }.first { it.question == item.question }
                assertEquals(original.choices[original.answer], item.choices[item.correctIndex])
            }
        }
    }

    @Test
    fun unshuffledKeepsOrder() {
        val items = buildQuiz(bank.sections, shuffle = false)
        assertEquals(bank.sections.first().questions.first().question, items.first().question)
    }
}
