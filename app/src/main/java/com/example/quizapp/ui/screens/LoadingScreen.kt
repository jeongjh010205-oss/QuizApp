package com.example.quizapp.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.quizapp.R
import kotlinx.coroutines.delay

@Composable
fun LoadingScreen(onLoadingFinished: () -> Unit) {
    // 💡 3단계 로딩 상태 정의
    val loadingStages = remember {
        listOf(
            "리소스 로딩 중...",
            "기깔나는 문제 만드는 중...",
            "최종 화면 구성 중..."
        )
    }

    var progress by remember { mutableFloatStateOf(0f) }
    var currentStageIndex by remember { mutableIntStateOf(0) }
    var currentMessage by remember { mutableStateOf(loadingStages.first()) }

    // 로딩 시뮬레이션 및 텍스트 업데이트
    LaunchedEffect(Unit) {
        val totalTime = 2000L // 총 로딩 시간
        val stageDuration = totalTime / loadingStages.size // 각 단계별 시간

        // 1. 각 단계별 메시지 및 프로그레스 업데이트
        loadingStages.forEachIndexed { index, message ->
            currentMessage = message // 메시지 업데이트

            val startProgress = index.toFloat() / loadingStages.size
            val endProgress = (index + 1).toFloat() / loadingStages.size

            val steps = 20 // 각 단계 내에서 프로그레스 업데이트 횟수
            val delayPerStep = stageDuration / steps

            for (i in 1..steps) {
                delay(delayPerStep)
                // 현재 단계 내의 진행률 계산
                progress = startProgress + (endProgress - startProgress) * (i / steps.toFloat())
            }
            currentStageIndex = index // 단계 인덱스 업데이트
        }

        // 2. 로딩 완료 후 메인 화면으로 이동
        onLoadingFinished()
    }

    // 배경 그라데이션 및 애니메이션
    val gradientColors = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.tertiary
    )

    val offsetAnimation by animateFloatAsState(
        targetValue = if (progress == 0f) 0f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "background_gradient_offset"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = gradientColors,
                    startY = 0f,
                    endY = 1000f * offsetAnimation
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // 앱 로고 이미지 표시
            Image(
                painter = painterResource(id = R.drawable.ic_app_icon),
                contentDescription = "도전 퀴즈왕 로고",
                modifier = Modifier
                    .size(200.dp)
                    .padding(bottom = 16.dp)
            )

            // 로딩 메시지 업데이트
            Text(
                text = currentMessage,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // 프로그레스 바
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(8.dp),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.3f)
            )
        }
    }
}