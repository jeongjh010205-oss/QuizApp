// File: IncorrectNoteScreen.kt (전체 교체)

package com.example.quizapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.quizapp.Data.IncorrectAnswer
import com.example.quizapp.Data.RankRecord
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.material3.ExperimentalMaterial3Api

// ----------------------------------------------------
// 오답 노트 메인 화면
// ----------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncorrectNoteScreen(
    rankRecords: List<RankRecord>, // 모든 랭킹 기록 (노트북 세션)
    incorrectAnswers: MutableList<IncorrectAnswer>, // 모든 오답 기록 (데이터 원본)
    onDeleteRecords: (Set<String>) -> Unit, // 삭제 콜백
    onNavigateToDetail: (String) -> Unit // 상세 보기 이동 콜백
) {
    // 상태 관리
    var isSelectionMode by remember { mutableStateOf(false) } // 선택 모드 활성화 여부
    val selectedSessions = remember { mutableStateListOf<String>() } // 선택된 Session ID 리스트
    var showDeleteDialog by remember { mutableStateOf(false) }

    // 랭킹 기록을 오답 노트 세션 리스트로 사용
    val noteSessions = rankRecords.filter { it.score + incorrectAnswers.filter{ i -> i.sessionId == it.sessionId}.size > 0 } // 오답이 있거나 점수가 있는 기록만 표시

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isSelectionMode) "${selectedSessions.size}개 선택됨" else "📖 오답 노트") },
                actions = {
                    if (isSelectionMode) {
                        // 1. 삭제 버튼
                        IconButton(onClick = {
                            if (selectedSessions.isNotEmpty()) showDeleteDialog = true
                        }) {
                            Icon(Icons.Filled.Delete, contentDescription = "선택 항목 삭제", tint = Color.Red)
                        }
                        // 2. 취소 버튼
                        TextButton(onClick = {
                            isSelectionMode = false
                            selectedSessions.clear()
                        }) { Text("취소") }
                    } else {
                        // 3. 선택하기 버튼
                        TextButton(onClick = { isSelectionMode = true }) { Text("선택하기") }
                    }
                }
            )
        }
    ) { paddingValues ->
        if (noteSessions.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("아직 퀴즈 기록이 없습니다.", style = MaterialTheme.typography.titleMedium)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.padding(paddingValues).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(noteSessions) { record ->
                val sessionIncorrects = incorrectAnswers.filter { it.sessionId == record.sessionId }

                NoteSessionItem(
                    record = record,
                    numIncorrect = sessionIncorrects.size,
                    isSelectionMode = isSelectionMode,
                    isSelected = record.sessionId in selectedSessions,
                    onToggleSelect = {
                        if (it) selectedSessions.add(record.sessionId) else selectedSessions.remove(record.sessionId)
                    },
                    onViewDetails = { onNavigateToDetail(record.sessionId) }
                )
            }
        }
    }

    // 삭제 확인 다이얼로그
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("오답 노트 삭제") },
            text = { Text("선택된 ${selectedSessions.size}개의 오답 기록을 영구적으로 삭제하시겠습니까? (랭킹 기록도 삭제됩니다)") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteRecords(selectedSessions.toSet()) // 삭제 콜백 실행
                    isSelectionMode = false
                    selectedSessions.clear()
                    showDeleteDialog = false
                }) { Text("삭제", color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("취소") }
            }
        )
    }
}

// ----------------------------------------------------
// 리스트 아이템: 랭킹 기록별 노트 세션
// ----------------------------------------------------
@Composable
fun NoteSessionItem(
    record: RankRecord,
    numIncorrect: Int,
    isSelectionMode: Boolean,
    isSelected: Boolean,
    onToggleSelect: (Boolean) -> Unit,
    onViewDetails: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) }
    val dateString = formatter.format(Date(record.timestamp))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = {
                if (isSelectionMode) {
                    onToggleSelect(!isSelected)
                } else {
                    onViewDetails()
                }
            }),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // 좌측: 닉네임, 시간, 점수 요약
            Column(modifier = Modifier.weight(1f)) {
                Text(record.nickname, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(dateString, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Text("점수: ${record.score}점 | 틀린 개수: ${numIncorrect}개", style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.width(16.dp))

            // 우측: 체크박스 또는 상세 보기 아이콘
            if (isSelectionMode) {
                Checkbox(checked = isSelected, onCheckedChange = onToggleSelect)
            } else {
                Icon(Icons.Filled.Info, contentDescription = "상세 보기", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}