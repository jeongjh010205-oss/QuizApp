package com.example.quizapp.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.quizapp.Data.QuizQuestion
import com.example.quizapp.Data.IncorrectAnswer
import com.example.quizapp.utils.SoundManager
import com.example.quizapp.utils.SoundResources
import androidx.compose.material3.ExperimentalMaterial3Api

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    questions: List<QuizQuestion>,
    onQuizFinished: (finalScore: Int, incorrects: List<IncorrectAnswer>) -> Unit,
    quizSessionId: String
) {
    val context = LocalContext.current
    val soundManager = remember { SoundManager(context) }

    DisposableEffect(Unit) {
        onDispose { soundManager.release() }
    }

    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var currentScore by remember { mutableIntStateOf(0) }
    val incorrects = remember { mutableListOf<IncorrectAnswer>() }
    var selectedAnswerIndex: Int? by remember { mutableStateOf(null) }
    var answerChecked by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf("") }
    var uiUpdateKey by remember { mutableIntStateOf(0) }

    val currentQuestion = questions.getOrNull(currentQuestionIndex)

    val onEndQuiz = {
        onQuizFinished(currentScore, incorrects)
    }

    val onCheckAnswer = {
        if (selectedAnswerIndex != null) {
            val submittedIndex = selectedAnswerIndex!!
            val isCorrect = checkAndRecordAnswer(
                question = currentQuestion!!,
                submittedIndex = submittedIndex,
                onScoreIncrease = { currentScore++ },
                onRecordIncorrect = { incorrects.add(it) },
                quizSessionIndex = currentQuestionIndex,
                sessionId = quizSessionId
            )

            if (isCorrect) {
                soundManager.playSound(SoundResources.CORRECT)
                feedbackMessage = "정답입니다! 딩동댕! 🎉"
            } else {
                soundManager.playSound(SoundResources.INCORRECT)
                feedbackMessage = "오답입니다! 삐! ❌"
            }
            answerChecked = true
            uiUpdateKey++
        }
    }

    val onNextQuestion = {
        if (currentQuestionIndex < questions.size - 1) {
            currentQuestionIndex++
            selectedAnswerIndex = null
            answerChecked = false
            feedbackMessage = ""
            uiUpdateKey++
        } else {
            onQuizFinished(currentScore, incorrects)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("퀴즈 풀기 - ${currentQuestion?.subject}") },
                // 💡 TopAppBar Actions에 중도 종료 버튼 컴포넌트 호출
                actions = {
                    QuizEndButton(onEndQuiz)
                }
            )
        }
    ) { paddingValues ->
        key(uiUpdateKey) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (currentQuestion == null) return@Column

                Text(
                    text = "문제 ${currentQuestionIndex + 1} / ${questions.size}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = currentQuestion.questionText,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(20.dp)
                    )
                }

                currentQuestion.options.forEachIndexed { index, option ->
                    val isSelected = index == selectedAnswerIndex
                    val isCorrectAnswer = index == currentQuestion.correctAnswerIndex

                    val targetColor = when {
                        answerChecked && isCorrectAnswer -> Color(0xFF4CAF50)
                        answerChecked && isSelected && !isCorrectAnswer -> Color(0xFFF44336)
                        isSelected && !answerChecked -> MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }

                    val colorState = animateColorAsState(
                        targetValue = targetColor,
                        animationSpec = tween(durationMillis = 0),
                        label = "OptionColor"
                    ).value

                    QuizOptionButton(
                        text = option,
                        backgroundColor = colorState,
                        onClick = {
                            if (!answerChecked) selectedAnswerIndex = index
                        },
                        enabled = !answerChecked
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                if (feedbackMessage.isNotEmpty()) {
                    Text(
                        text = feedbackMessage,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }

                Button(
                    onClick = {
                        if (answerChecked) { onNextQuestion() } else { onCheckAnswer() }
                    },
                    enabled = selectedAnswerIndex != null,
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(50.dp)
                ) {
                    // 마지막 문제일 경우 버튼 텍스트 변경
                    Text(if (currentQuestionIndex == questions.size - 1 && answerChecked) "결과 보기" else if (answerChecked) "다음 문제로" else "정답 확인")
                }
            }
        }
    }
}

//수정된 QuizEndButton: Secondary Color 사용 및 ElevatedButton 강제 적용
@Composable
fun QuizEndButton(onEndQuiz: () -> Unit) {
    var showConfirmDialog by remember { mutableStateOf(false) }

    ElevatedButton(
        onClick = { showConfirmDialog = true },
        // Secondary Container Color를 사용하여 TopAppBar 배경색과 명확히 구분
        colors = ButtonDefaults.elevatedButtonColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer // 대비되는 텍스트 색상
        ),
        modifier = Modifier.padding(end = 8.dp) // 오른쪽 여백
    ) {
        Text("제출", fontWeight = FontWeight.SemiBold)
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("퀴즈 종료 및 제출") },
            text = { Text("현재까지의 점수로 퀴즈를 종료하고 답안을 제출하시겠습니까?") },
            confirmButton = {
                TextButton(onClick = onEndQuiz) {
                    Text("제출 및 종료")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("취소")
                }
            }
        )
    }
}


@Composable
fun QuizOptionButton(
    text: String,
    backgroundColor: Color,
    onClick: () -> Unit,
    enabled: Boolean
) {
    val contentColor = if (backgroundColor == MaterialTheme.colorScheme.surfaceVariant ||
        backgroundColor.value == MaterialTheme.colorScheme.primary.copy(alpha = 0.8f).value)
        MaterialTheme.colorScheme.onSurfaceVariant
    else
        Color.White

    ElevatedButton(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.elevatedButtonColors(
            containerColor = backgroundColor,
            contentColor = contentColor,
            disabledContainerColor = backgroundColor,
            disabledContentColor = contentColor
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .height(60.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}


fun checkAndRecordAnswer(
    question: QuizQuestion,
    submittedIndex: Int,
    onScoreIncrease: () -> Unit,
    onRecordIncorrect: (IncorrectAnswer) -> Unit,
    quizSessionIndex: Int,
    sessionId: String
): Boolean {
    val isCorrect = question.correctAnswerIndex == submittedIndex
    if (isCorrect) {
        onScoreIncrease()
    } else {
        onRecordIncorrect(IncorrectAnswer(question, submittedIndex, quizSessionIndex + 1, sessionId))
    }
    return isCorrect
}