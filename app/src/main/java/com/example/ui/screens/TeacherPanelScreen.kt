package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.i18n.Strings
import com.example.model.LocalizedText
import com.example.model.QuizDifficulty
import com.example.model.QuizQuestion
import com.example.model.QuizType
import com.example.model.UserProgress
import com.example.model.VocabSet
import com.example.model.VocabTerm
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalExtraColors

@Composable
fun TeacherPanelScreen(
    progress: UserProgress,
    onUpdatePin: (String) -> Unit,
    onAddCustomVocab: (VocabTerm) -> Unit,
    onDeleteCustomVocab: (String) -> Unit,
    onAddCustomQuestion: (QuizQuestion) -> Unit,
    onDeleteCustomQuestion: (String) -> Unit,
    onImportJson: (String) -> Boolean,
    onClearImported: () -> Unit
) {
    val lang = progress.language
    val extra = LocalExtraColors.current
    var unlocked by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    if (!unlocked) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GlassCard {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = "PIN Lock", tint = extra.cyan)
                    Text(Strings.t(Strings.tileTeacher, lang), style = MaterialTheme.typography.titleLarge)
                    Text(Strings.t(Strings.teacherEnterPin, lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it; pinError = false },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        label = { Text("PIN") },
                        modifier = Modifier.fillMaxWidth().testTag("teacher_pin_input")
                    )
                    if (pinError) {
                        Text(Strings.t(Strings.wrongPin, lang), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    Button(
                        onClick = {
                            if (pinInput == progress.teacherPin) unlocked = true else pinError = true
                        },
                        modifier = Modifier.fillMaxWidth().testTag("teacher_unlock_btn")
                    ) {
                        Text(Strings.t(Strings.unlock, lang))
                    }
                }
            }
        }
        return
    }

    var tab by remember { mutableIntStateOf(0) }
    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Results", maxLines = 1) })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("+ Vocab", maxLines = 1) })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("+ Quiz", maxLines = 1) })
            Tab(selected = tab == 3, onClick = { tab = 3 }, text = { Text("PIN", maxLines = 1) })
        }

        when (tab) {
            0 -> {
                var jsonInput by remember { mutableStateOf("") }
                var statusMsg by remember { mutableStateOf<String?>(null) }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        GlassCard {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Import Student Export JSON", style = MaterialTheme.typography.titleMedium, color = extra.cyan)
                                OutlinedTextField(
                                    value = jsonInput,
                                    onValueChange = { jsonInput = it },
                                    placeholder = { Text("{\"cadetName\":\"Ali\",\"xp\":240,\"wordsLearned\":18,\"quizAccuracy\":90}") },
                                    minLines = 3,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            val ok = onImportJson(jsonInput)
                                            statusMsg = if (ok) "Imported successfully!" else "Invalid JSON format"
                                            if (ok) jsonInput = ""
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Import JSON")
                                    }
                                    OutlinedButton(onClick = onClearImported) {
                                        Text("Clear")
                                    }
                                }
                                statusMsg?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = extra.gold) }
                            }
                        }
                    }
                    items(progress.importedClassResults) { entry ->
                        GlassCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text(entry.cadetName, style = MaterialTheme.typography.titleSmall)
                                    Text("Words: ${entry.wordsLearned} • Accuracy: ${entry.quizAccuracy}% • Games: ${entry.gamesPlayed}", style = MaterialTheme.typography.bodySmall)
                                }
                                Text("${entry.xp} XP", style = MaterialTheme.typography.titleMedium, color = extra.gold)
                            }
                        }
                    }
                }
            }

            1 -> {
                var en by remember { mutableStateOf("") }
                var ru by remember { mutableStateOf("") }
                var uz by remember { mutableStateOf("") }
                var def by remember { mutableStateOf("") }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        GlassCard {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Add Custom Vocabulary Term", style = MaterialTheme.typography.titleMedium, color = extra.cyan)
                                OutlinedTextField(value = en, onValueChange = { en = it }, label = { Text("English term") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = ru, onValueChange = { ru = it }, label = { Text("Russian translation") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = uz, onValueChange = { uz = it }, label = { Text("Uzbek translation") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = def, onValueChange = { def = it }, label = { Text("Simple English definition") }, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        if (en.isNotBlank() && ru.isNotBlank() && uz.isNotBlank()) {
                                            onAddCustomVocab(
                                                VocabTerm(
                                                    id = "cv_${System.currentTimeMillis()}",
                                                    word = en.trim(),
                                                    ipa = "",
                                                    partOfSpeech = "custom",
                                                    set = VocabSet.PROCEDURES,
                                                    definitionEn = def.ifBlank { en.trim() },
                                                    exampleEn = "Cadets practice the term '${en.trim()}'.",
                                                    ru = ru.trim(),
                                                    uz = uz.trim(),
                                                    isCustom = true
                                                )
                                            )
                                            en = ""; ru = ""; uz = ""; def = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Save Term")
                                }
                            }
                        }
                    }
                    items(progress.customVocab, key = { it.id }) { v ->
                        GlassCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(v.word, style = MaterialTheme.typography.titleSmall)
                                    Text("${v.ru} / ${v.uz}", style = MaterialTheme.typography.bodySmall, color = extra.cyan)
                                }
                                IconButton(onClick = { onDeleteCustomVocab(v.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                var prompt by remember { mutableStateOf("") }
                var optA by remember { mutableStateOf("") }
                var optB by remember { mutableStateOf("") }
                var optC by remember { mutableStateOf("") }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        GlassCard {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Add Custom Quiz Question (Option A = Correct)", style = MaterialTheme.typography.titleMedium, color = extra.cyan)
                                OutlinedTextField(value = prompt, onValueChange = { prompt = it }, label = { Text("Question prompt (EN)") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Correct Answer (A)") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Distractor (B)") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Distractor (C)") }, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        if (prompt.isNotBlank() && optA.isNotBlank() && optB.isNotBlank()) {
                                            val opts = listOf(optA.trim(), optB.trim(), optC.trim()).filter { it.isNotBlank() }
                                            onAddCustomQuestion(
                                                QuizQuestion(
                                                    id = "cq_${System.currentTimeMillis()}",
                                                    difficulty = QuizDifficulty.RECRUIT,
                                                    type = QuizType.MULTIPLE_CHOICE,
                                                    promptEn = prompt.trim(),
                                                    options = opts,
                                                    correctIndex = 0,
                                                    explanation = LocalizedText("Instructor question: ${optA.trim()}", "Вопрос преподавателя: ${optA.trim()}", "O'qituvchi savoli: ${optA.trim()}"),
                                                    isCustom = true
                                                )
                                            )
                                            prompt = ""; optA = ""; optB = ""; optC = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Add Question")
                                }
                            }
                        }
                    }
                    items(progress.customQuestions, key = { it.id }) { q ->
                        GlassCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(q.promptEn, style = MaterialTheme.typography.titleSmall)
                                    Text("Answer: ${q.options.firstOrNull().orEmpty()}", style = MaterialTheme.typography.bodySmall, color = extra.success)
                                }
                                IconButton(onClick = { onDeleteCustomQuestion(q.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                var newPin by remember { mutableStateOf("") }
                var savedNote by remember { mutableStateOf(false) }
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    GlassCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Change Instructor PIN", style = MaterialTheme.typography.titleMedium)
                            OutlinedTextField(
                                value = newPin,
                                onValueChange = { newPin = it; savedNote = false },
                                label = { Text("New PIN (min 4 chars)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    if (newPin.length >= 4) {
                                        onUpdatePin(newPin)
                                        savedNote = true
                                        newPin = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Update PIN")
                            }
                            if (savedNote) {
                                Text("PIN updated!", color = extra.success, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
