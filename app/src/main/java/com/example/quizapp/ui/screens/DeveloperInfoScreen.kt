package com.example.quizapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.quizapp.R // R 파일 import (drawable 리소스 접근용)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperInfoScreen(onBack: () -> Unit) {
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
                title = { Text("만든 사람", color = MaterialTheme.colorScheme.onPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack, // 💡 뒤로 가기 아이콘 사용
                            contentDescription = "뒤로 가기",
                            tint = MaterialTheme.colorScheme.onPrimary // 아이콘 색상 조정
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent, // 투명 처리
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        containerColor = Color.Transparent, // Scaffold 배경 투명하게
        modifier = Modifier.background(brush = backgroundBrush).fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally, // 중앙 정렬
            verticalArrangement = Arrangement.SpaceBetween // 내용물 상하 배치
        ) {
            Spacer(modifier = Modifier.height(32.dp)) // 상단 여백

            // 1. 제작자 정보
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.85f) // 너비 제한
                    .wrapContentHeight(), // 높이 자동 조절
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)) // 약간 투명한 흰색
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally // 중앙 정렬
                ) {
                    Text(
                        "제작자 정보",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        "동국대학교 융합보안학과 2023113183 김영우",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        "동국대학교 정보통신공학과 2021112093 정재홍",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        "앱 버젼 : ver 0.1",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp)) // 중앙 여백

            // 2. 배경 그림 (중앙에 배치)
            Image(
                painter = painterResource(id = R.drawable.ic_info_dongguk_background), // 💡 배경 이미지 리소스
                contentDescription = "동국대학교 로고",
                modifier = Modifier
                    .size(200.dp) // 정사각형 크기
                    .align(Alignment.CenterHorizontally)
                    .background(Color.Transparent), // 이미지 자체는 배경색과 관계없이 투명하게
                contentScale = ContentScale.Fit // 늘리지 않고 비율 유지
            )

            Spacer(modifier = Modifier.height(32.dp)) // 하단 여백

            // 3. 안내 문구 (하단 고정)
            Text(
                text = "본 앱은 2025년도 2학기 '모바일소프트웨어' 과제 제출을 위한 앱입니다.",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.8f), // 흰색에 투명도 적용
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            )
        }
    }
}