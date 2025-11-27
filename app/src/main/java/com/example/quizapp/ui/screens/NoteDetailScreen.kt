package com.example.quizapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.quizapp.Data.IncorrectAnswer
import androidx.compose.material3.ExperimentalMaterial3Api

// ----------------------------------------------------
// 오답 노트 상세 화면:
// ----------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteDetailScreen(
    sessionIncorrects: List<IncorrectAnswer>,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("오답 노트 상세") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("←")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.padding(paddingValues).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "이 세션에서 ${sessionIncorrects.size}개의 문제를 틀렸습니다.",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }
            // ResultScreen과 동일한 IncorrectResultItem을 사용하여 상세 문제 표시
            items(sessionIncorrects) { incorrect ->
                IncorrectResultItem(incorrect = incorrect)
            }
        }
    }
}