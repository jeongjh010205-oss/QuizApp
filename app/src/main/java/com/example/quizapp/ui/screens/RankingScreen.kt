package com.example.quizapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.quizapp.Data.RankRecord
import androidx.compose.runtime.remember
import androidx.compose.ui.text.style.TextAlign
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RankingScreen(rankRecords: List<RankRecord>) {
    // 랭킹은 MainActivity에서 이미 내림차순(점수 높은 순)으로 정렬되어 전달

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("🏆 랭킹 보기 (내 게임 기록)") })
        }
    ) { paddingValues ->
        if (rankRecords.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("아직 랭킹 기록이 없습니다. 퀴즈를 풀어보세요!",
                    style = MaterialTheme.typography.titleMedium)
            }
            return@Scaffold
        }

        // 랭킹 목록 위에 컬럼 헤더 추가
        LazyColumn(
            modifier = Modifier.padding(paddingValues).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                RankingHeader()
                Spacer(modifier = Modifier.height(4.dp))
            }
            itemsIndexed(rankRecords) { index, record ->
                RankRecordItem(rank = index + 1, record = record)
            }
        }
    }
}

@Composable
fun RankingHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 순위 헤더
        Text(text = "순위", modifier = Modifier.weight(0.1f), fontWeight = FontWeight.Bold)
        // 닉네임 헤더
        Text(text = "닉네임", modifier = Modifier.weight(0.3f), fontWeight = FontWeight.Bold)
        // 점수 헤더
        Text(text = "점수", modifier = Modifier.weight(0.2f), fontWeight = FontWeight.Bold)
        // 시간 헤더
        Text(
            text = "기록 시간",
            modifier = Modifier.weight(0.4f),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End
        )
    }
}


@Composable
fun RankRecordItem(rank: Int, record: RankRecord) {
    val rankColor = when (rank) {
        1 -> Color(0xFFFFD700) // Gold
        2 -> Color(0xFFC0C0C0) // Silver
        3 -> Color(0xFFCD7F32) // Bronze
        else -> MaterialTheme.colorScheme.surfaceVariant // 일반
    }

    // 시간, 분, 초까지 포함한 포맷
    val formatter = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) }
    val dateString = formatter.format(Date(record.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (rank <= 3) rankColor.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 순위
            Text(
                text = "$rank",
                modifier = Modifier.weight(0.1f),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = if (rank <= 3) rankColor else MaterialTheme.colorScheme.onSurface
            )

            // 닉네임 표시
            Text(
                text = record.nickname,
                modifier = Modifier.weight(0.3f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            // 점수
            Text(
                text = "${record.score}점",
                modifier = Modifier.weight(0.2f),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            // 날짜 (시, 분, 초 포함)
            Text(
                text = dateString,
                modifier = Modifier.weight(0.4f),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.End
            )
        }
    }
}