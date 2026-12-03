package com.studyquiz.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

private val CorrectGreen = Color(0xFF2E7D32)
private val WrongRed = Color(0xFFC62828)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
                Surface(Modifier.fillMaxSize()) {
                    QuizApp()
                }
            }
        }
    }
}

@Composable
fun QuizApp(vm: QuizViewModel = viewModel()) {
    val bank = vm.bank
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp)) {
        if (bank == null) {
            Text("Couldn't load questions", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            Text(vm.loadError ?: "Unknown error")
            return@Column
        }
        when (vm.screen) {
            Screen.Home -> HomeScreen(vm, bank)
            Screen.Quiz -> {
                BackHandler { vm.goHome() }
                QuizScreen(vm)
            }
            Screen.Results -> {
                BackHandler { vm.goHome() }
                ResultsScreen(vm)
            }
        }
    }
}

@Composable
private fun HomeScreen(vm: QuizViewModel, bank: QuestionBank) {
    val total = bank.sections.sumOf { it.questions.size }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(bank.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("$total questions in ${bank.sections.size} sections", style = MaterialTheme.typography.bodyMedium)
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Shuffle", style = MaterialTheme.typography.titleMedium)
                    Text("Mix up questions and answer choices", style = MaterialTheme.typography.bodySmall)
                }
                Switch(checked = vm.shuffle, onCheckedChange = { vm.shuffle = it })
            }
        }
        item {
            Button(onClick = vm::startAll, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                Text("Start all sections ($total)")
            }
        }
        item {
            Text("Or pick a section", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        }
        items(bank.sections) { section ->
            OutlinedCard(onClick = { vm.startSection(section) }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(section.name, style = MaterialTheme.typography.titleMedium)
                    Text("${section.questions.size} questions", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun QuizScreen(vm: QuizViewModel) {
    val item = vm.current ?: return
    val selected = vm.selected
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Question ${vm.index + 1} of ${vm.items.size}",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(1f),
            )
            Text("Score: ${vm.score}", style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { (vm.index + 1f) / vm.items.size },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))
        Text(item.section, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(4.dp))
        Text(item.question, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(20.dp))

        item.choices.forEachIndexed { i, choice ->
            val letter = 'A' + i
            val isCorrect = i == item.correctIndex
            val isChosen = i == selected
            val borderColor = when {
                selected == null -> MaterialTheme.colorScheme.outline
                isCorrect -> CorrectGreen
                isChosen -> WrongRed
                else -> MaterialTheme.colorScheme.outlineVariant
            }
            val container = when {
                selected == null -> MaterialTheme.colorScheme.surface
                isCorrect -> CorrectGreen.copy(alpha = 0.12f)
                isChosen -> WrongRed.copy(alpha = 0.12f)
                else -> MaterialTheme.colorScheme.surface
            }
            val mark = when {
                selected == null -> ""
                isCorrect -> "  ✓"
                isChosen -> "  ✗"
                else -> ""
            }
            OutlinedCard(
                onClick = { vm.choose(i) },
                enabled = selected == null,
                border = BorderStroke(if (selected != null && (isCorrect || isChosen)) 2.dp else 1.dp, borderColor),
                colors = CardDefaults.outlinedCardColors(
                    containerColor = container,
                    disabledContainerColor = container,
                    disabledContentColor = MaterialTheme.colorScheme.onSurface,
                ),
                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
            ) {
                Text("$letter.  $choice$mark", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyLarge)
            }
        }

        if (selected != null) {
            Spacer(Modifier.height(12.dp))
            val right = selected == item.correctIndex
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = (if (right) CorrectGreen else WrongRed).copy(alpha = 0.12f),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        if (right) "Correct!" else "Not quite",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (right) CorrectGreen else WrongRed,
                    )
                    if (!right) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Correct answer: ${'A' + item.correctIndex}. ${item.choices[item.correctIndex]}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    if (item.explanation.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text("Why: ${item.explanation}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Button(onClick = vm::next, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                Text(if (vm.index + 1 < vm.items.size) "Next question" else "See results")
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = vm::goHome, modifier = Modifier.fillMaxWidth()) {
            Text("Quit to menu")
        }
    }
}

@Composable
private fun ResultsScreen(vm: QuizViewModel) {
    val total = vm.answers.size
    val pct = if (total == 0) 0 else vm.score * 100 / total
    val bySection = vm.answers.groupBy { it.item.section }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text(vm.quizTitle, style = MaterialTheme.typography.labelLarge)
            Text("${vm.score} / $total  ($pct%)", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        }
        if (bySection.size > 1) {
            item { Text("By section", style = MaterialTheme.typography.titleMedium) }
            items(bySection.entries.toList()) { (name, list) ->
                Row(Modifier.fillMaxWidth()) {
                    Text(name, modifier = Modifier.weight(1f))
                    Text("${list.count { it.correct }} / ${list.size}")
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                if (vm.missed.isNotEmpty()) {
                    Button(onClick = vm::retryMissed, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                        Text("Retry the ${vm.missed.size} I missed")
                    }
                }
                OutlinedButton(onClick = vm::restart, modifier = Modifier.fillMaxWidth()) { Text("Take this quiz again") }
                OutlinedButton(onClick = vm::goHome, modifier = Modifier.fillMaxWidth()) { Text("Back to menu") }
            }
        }
        if (vm.missed.isNotEmpty()) {
            item { Text("Review what you missed", style = MaterialTheme.typography.titleMedium) }
            items(vm.missed) { a ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text(a.item.section, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text(a.item.question, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text("Your answer: ${a.item.choices[a.chosenIndex]}", color = WrongRed)
                        Text("Correct: ${a.item.choices[a.item.correctIndex]}", color = CorrectGreen)
                        if (a.item.explanation.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text("Why: ${a.item.explanation}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
