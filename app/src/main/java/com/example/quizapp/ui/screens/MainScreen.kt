package com.example.quizapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.ExitToApp // AutoMirrored 버전
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onNavigateToQuizSubject: () -> Unit,
    onNavigateToIncorrectNote: () -> Unit,
    onNavigateToRanking: () -> Unit,
    onNavigateToDeveloperInfo: () -> Unit,
    onExitApp: () -> Unit
) {
    // 종료 확인 다이얼로그 상태
    var showExitDialog by remember { mutableStateOf(false) }

    // 배경 그라데이션 설정
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.8f),
            MaterialTheme.colorScheme.secondary
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("도전 퀴즈왕", color = MaterialTheme.colorScheme.onPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        containerColor = Color.Transparent,
        modifier = Modifier.background(brush = backgroundBrush).fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. 앱 타이틀 및 환영 메시지
            Text(
                text = "최고의 퀴즈왕에 도전하세요!",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(top = 16.dp, bottom = 48.dp)
            )

            // 2. 핵심 기능 버튼 그룹을 Card 안에 넣어 시각적으로 묶음
            Card(
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
                modifier = Modifier.fillMaxWidth().weight(1f).padding(bottom = 24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp).fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MainIconTextButton(
                        text = "퀴즈 풀기 시작",
                        icon = Icons.Filled.PlayArrow,
                        onClick = onNavigateToQuizSubject,
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    MainIconTextButton(
                        text = "오답 노트 확인",
                        icon = Icons.Filled.Description,
                        onClick = onNavigateToIncorrectNote,
                        containerColor = MaterialTheme.colorScheme.tertiary
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    MainIconTextButton(
                        text = "나의 랭킹 보기",
                        icon = Icons.Filled.EmojiEvents,
                        onClick = onNavigateToRanking,
                        containerColor = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            // 3. 하단 시스템 버튼 그룹
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 만든 사람 버튼 (왼쪽)
                SystemTextButton(
                    text = "만든 사람",
                    icon = Icons.Filled.Code,
                    onClick = onNavigateToDeveloperInfo,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(16.dp))

                // 앱 종료 버튼 (오른쪽)
                SystemTextButton(
                    text = "앱 종료",
                    // 바로 종료 대신 다이얼로그 상태를 true로 설정
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    onClick = { showExitDialog = true },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    // 대화상자 표시 로직 (Scaffold 바깥, 함수 내부에 위치)
    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("앱 종료 확인") },
            text = { Text("정말 애플리케이션을 종료하시겠습니까?") },
            confirmButton = {
                TextButton(onClick = onExitApp) { // '예' 버튼 클릭 시 최종 종료 콜백 실행
                    Text("예")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) { // '아니오' 버튼 클릭 시 다이얼로그 닫기
                    Text("아니오")
                }
            }
        )
    }
}

@Composable
fun MainIconTextButton(text: String, icon: ImageVector, onClick: () -> Unit, containerColor: Color) {
    ElevatedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp),
        contentPadding = PaddingValues(16.dp),
        colors = ButtonDefaults.elevatedButtonColors(
            containerColor = containerColor,
            contentColor = Color.White
        ),
        elevation = ButtonDefaults.elevatedButtonElevation(defaultElevation = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SystemTextButton(text: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier) {
    TextButton(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.textButtonColors(
            contentColor = Color.White.copy(alpha = 0.9f)
        )
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text, style = MaterialTheme.typography.labelMedium)
        }
    }
}
