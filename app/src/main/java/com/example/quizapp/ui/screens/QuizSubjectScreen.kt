package com.example.quizapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.quizapp.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizSubjectScreen(
    onSelectSubject: (String) -> Unit,
    availableSubjects: List<String>,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("퀴즈 주제를 선택하세요") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("←")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                text = "원하는 주제를 선택해 퀴즈를 시작하세요.",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                availableSubjects.forEach { subject ->
                    SubjectCard(
                        subject = subject,
                        onSelectSubject = onSelectSubject,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                    )
                }
            }
        }
    }
}

// 주제 카드뷰 컴포넌트는 MainScreen.kt에서 QuizSubjectScreen으로 이동
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectCard(subject: String, onSelectSubject: (String) -> Unit, modifier: Modifier = Modifier) {
    val imageResId = when (subject) {
        "영화" -> R.drawable.ic_subject_movie
        "상식" -> R.drawable.ic_subject_knowledge
        "역사" -> R.drawable.ic_subject_history
        else -> R.drawable.ic_subject_knowledge
    }

    Card(
        onClick = { onSelectSubject(subject) },
        modifier = modifier
            .height(200.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 주제 이미지
            Image(
                painter = painterResource(id = imageResId),
                contentDescription = subject,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
            // 주제 텍스트
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = subject,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}