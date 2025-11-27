package com.example.quizapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.quizapp.Data.IncorrectAnswer
import com.example.quizapp.Data.QuizQuestion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    finalScore: Int,
    totalQuestions: Int,
    onNavigateToMain: (String, Int) -> Unit,
    latestIncorrects: List<IncorrectAnswer>,
    sessionQuestions: List<QuizQuestion> // Main Activity에서 전달받은 정확한 퀴즈 문제 리스트
) {
    val numIncorrect = latestIncorrects.size
    val numCorrect = finalScore
    val numAnswered = numCorrect + numIncorrect

    // 오답 문제의 세션 순번만 추출
    val incorrectSessionNumbers = remember { latestIncorrects.map { it.quizSessionNumber }.toSet() }

    // 맞은 문제 객체 리스트 생성
    // 틀리지 않았고 (순번이 오답 목록에 없고), 푼 문제 수 내에 있는 문제만 포함
    val correctQuestions = remember(sessionQuestions, numIncorrect) {
        sessionQuestions.filterIndexed { index, _ ->
            (index + 1) !in incorrectSessionNumbers && (index + 1) <= numAnswered
        }
    }

    // 닉네임 입력 상태 및 콜백
    var nickname by remember { mutableStateOf("") }
    val onSaveAndNavigate = {
        val finalNickname = nickname.ifBlank { "익명" }
        onNavigateToMain(finalNickname, finalScore)
    }

    // 최종 피드백 메시지 결정
    val finalFeedback = when {
        numAnswered == 0 -> "🔔 문제를 풀지 않았습니다."
        numCorrect == totalQuestions -> "🎉 모든 문제를 맞추셨습니다! 🎉"
        numAnswered < totalQuestions -> "🔔 퀴즈를 중도 제출했습니다."
        numIncorrect > 0 -> "❌ 퀴즈가 종료되었습니다. 오답을 확인해주세요."
        else -> "🎉 모든 문제를 맞추셨습니다! 🎉"
    }


    Scaffold(
        topBar = {
            TopAppBar(title = { Text("📋 퀴즈 결과") })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. 최종 점수 요약 표시
            Text(
                text = "최종 점수: $finalScore 점",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // 2. 정답/총 문제 수 표시
            Text(
                text = "맞춘 문제 개수: $numCorrect / $totalQuestions 문제",
                style = MaterialTheme.typography.titleLarge,
                color = if (numCorrect == totalQuestions) Color(0xFF4CAF50) else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // 닉네임 입력 UI
            OutlinedTextField(
                value = nickname,
                onValueChange = { if (it.length <= 10) nickname = it },
                label = { Text("랭킹에 표시될 닉네임을 입력하세요 (최대 10자)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onSaveAndNavigate() }),
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
            )

            // 최종 피드백 메시지
            Text(
                text = finalFeedback,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (numAnswered == 0 || numIncorrect > 0) MaterialTheme.colorScheme.error else Color(0xFF4CAF50),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // 3. 오답 목록 및 정답 목록 표시 구역
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 3-A. 맞은 문제 구역 (왼쪽)
                if (numCorrect > 0) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "✅ 맞은 문제 (${correctQuestions.size}개)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF4CAF50),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(correctQuestions) { question ->
                                // 💡 수정: sessionQuestions에서 index를 찾아 순번으로 전달
                                val sessionNum = sessionQuestions.indexOf(question) + 1
                                CorrectResultItem(question = question, quizSessionNumber = sessionNum)
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                        }
                    }
                }

                // 3-B. 틀린 문제 구역 (오른쪽)
                if (numIncorrect > 0) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "❌ 틀린 문제 (${numIncorrect}개)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Red,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(latestIncorrects) { incorrect ->
                                IncorrectResultItem(incorrect = incorrect)
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                        }
                    }
                }
            }


            // 4. 메인 화면으로 버튼
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { onSaveAndNavigate() },
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(60.dp)
            ) {
                Text("닉네임 저장 및 메인 화면으로", style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}


// 맞은 문제 상세 표시
@Composable
fun CorrectResultItem(question: QuizQuestion, quizSessionNumber: Int) { // 💡 quizSessionNumber 인자 추가
    val correctAnswerText = question.options[question.correctAnswerIndex]

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)), // 연한 녹색 배경
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // 전달받은 quizSessionNumber를 문제 번호로 사용
            Text(
                text = "문제 $quizSessionNumber. ${question.questionText}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4CAF50)
            )
            Spacer(modifier = Modifier.height(4.dp))

            // 정답 표시
            Text(
                text = "정답: ${correctAnswerText}",
                color = Color.DarkGray,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}


@Composable
fun IncorrectResultItem(incorrect: IncorrectAnswer) {
    val question = incorrect.question
    val submittedAnswerText = question.options[incorrect.submittedAnswerIndex]
    val correctAnswerText = question.options[question.correctAnswerIndex]

    Card(
        modifier = Modifier.fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "문제 ${incorrect.quizSessionNumber}. ${question.questionText}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))

            // 제출 답 vs 정답 표시
            Text(
                text = "제출한 답: ${submittedAnswerText}",
                color = Color.Red,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "정답: ${correctAnswerText}",
                color = Color(0xFF4CAF50),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}