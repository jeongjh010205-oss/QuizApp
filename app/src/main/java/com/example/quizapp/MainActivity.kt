package com.example.quizapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.quizapp.ui.screens.*
import com.example.quizapp.ui.theme.QuizAppTheme
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.quizapp.Data.IncorrectAnswer
import com.example.quizapp.Data.RankRecord
import com.example.quizapp.Data.dummyQuestions
import com.example.quizapp.Data.QuizQuestion
import java.time.LocalDate
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QuizAppTheme {
                QuizAppNavigation(this)
            }
        }
    }
}

// 네비게이션 경로 정의
object Destinations {
    const val LOADING = "loading"
    const val MAIN = "main"
    const val QUIZ_SUBJECT = "quiz_subject"
    const val QUIZ = "quiz/{subject}"
    const val RESULT = "result/{score}/{total}?sessionId={sessionId}"
    const val INCORRECT_NOTE = "incorrect_note"
    const val INCORRECT_NOTE_DETAIL = "note_detail/{sessionId}"
    const val RANKING = "ranking"
    const val DEVELOPER_INFO = "developer_info"
}

@Composable
fun QuizAppNavigation(activity: ComponentActivity) {
    val navController = rememberNavController()
    // [전역 상태] 오답 기록 및 랭킹 관리 (메모리 저장)
    val incorrectAnswers = remember { mutableStateListOf<IncorrectAnswer>() }
    val rankRecords = remember { mutableStateListOf<RankRecord>() }

    // [전역 상태] 퀴즈 세션의 문제 목록 저장 (데이터 꼬임 방지용 Map)
    val quizSessionMap = remember { mutableStateMapOf<String, List<QuizQuestion>>() }

    // 현재 활성화된 퀴즈 세션 ID
    var currentQuizSessionId: String by remember { mutableStateOf("") }


    NavHost(navController, startDestination = Destinations.LOADING) {

        // --- 0. 로딩 화면 ---
        composable(Destinations.LOADING) {
            LoadingScreen(onLoadingFinished = {
                navController.navigate(Destinations.MAIN) {
                    popUpTo(Destinations.LOADING) { inclusive = true }
                }
            })
        }

        // --- 1. 메인 화면 ---
        composable(Destinations.MAIN) {
            MainScreen(
                onNavigateToQuizSubject = { navController.navigate(Destinations.QUIZ_SUBJECT) },
                onNavigateToIncorrectNote = { navController.navigate(Destinations.INCORRECT_NOTE) },
                onNavigateToRanking = { navController.navigate(Destinations.RANKING) },
                onNavigateToDeveloperInfo = { navController.navigate(Destinations.DEVELOPER_INFO) },
                onExitApp = { activity.finish() }
            )
        }

        // --- 주제 선택 화면 ---
        composable(Destinations.QUIZ_SUBJECT) {
            QuizSubjectScreen(
                onSelectSubject = { subject ->
                    // 퀴즈 시작 전, 새 세션 ID 생성 및 네비게이션
                    currentQuizSessionId = UUID.randomUUID().toString()
                    navController.navigate("quiz/$subject")
                },
                availableSubjects = listOf("영화", "상식", "역사"),
                onBack = { navController.popBackStack() }
            )
        }

        // --- 2. 퀴즈 화면 ---
        composable(
            route = Destinations.QUIZ,
            arguments = listOf(navArgument("subject") { type = NavType.StringType })
        ) { backStackEntry ->
            val subject = backStackEntry.arguments?.getString("subject") ?: return@composable

            // 현재 퀴즈 세션 문제 목록 생성 및 Map에 저장
            val questionsForSubject = remember(subject) {
                val list = dummyQuestions.filter { it.subject == subject }.shuffled().take(15)
                quizSessionMap[currentQuizSessionId] = list // Map에 저장하여 ResultScreen에서 참조
                list
            }

            QuizScreen(
                questions = questionsForSubject,
                onQuizFinished = { finalScore, incorrects ->
                    incorrectAnswers.addAll(incorrects)

                    val totalQuestions = questionsForSubject.size
                    val timestamp = System.currentTimeMillis()

                    // 랭킹 기록 생성 및 저장
                    rankRecords.add(
                        RankRecord(
                            id = rankRecords.size + 1,
                            score = finalScore,
                            date = LocalDate.now().toString(),
                            nickname = "익명",
                            sessionId = currentQuizSessionId,
                            timestamp = timestamp
                        )
                    )
                    rankRecords.sortByDescending { it.score }

                    // 결과 화면으로 점수와 세션 ID 전달
                    navController.navigate("result/$finalScore/$totalQuestions?sessionId=$currentQuizSessionId") {
                        popUpTo(Destinations.MAIN) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                quizSessionId = currentQuizSessionId
            )
        }

        // --- 3. 결과 화면 ---
        composable(
            route = Destinations.RESULT,
            arguments = listOf(
                navArgument("score") { type = NavType.IntType },
                navArgument("total") { type = NavType.IntType },
                navArgument("sessionId") { type = NavType.StringType; nullable = true }
            )
        ) { backStackEntry ->
            val finalScore = backStackEntry.arguments?.getInt("score") ?: 0
            val totalQuestions = backStackEntry.arguments?.getInt("total") ?: 0
            val sessionId = backStackEntry.arguments?.getString("sessionId") ?: ""

            // 세션 ID를 기준으로 오답 목록을 필터링하여 전달
            val latestIncorrects = incorrectAnswers.filter {
                it.sessionId == sessionId
            }

            // Map에서 해당 세션의 문제 목록을 가져옴 (맞은 문제 상세 표시 위함)
            val sessionQuestions = remember(sessionId) {
                quizSessionMap[sessionId] ?: emptyList()
            }

            // 닉네임 저장 및 네비게이션 콜백 정의
            val onSaveAndNavigate = { nickname: String, score: Int ->
                // 임시 닉네임("익명")으로 저장된 랭킹 기록을 찾아 최종 닉네임으로 업데이트
                val targetRecord = rankRecords.find { it.score == score && it.nickname == "익명" }

                if (targetRecord != null) {
                    val updatedRecord = targetRecord.copy(nickname = nickname)
                    val index = rankRecords.indexOf(targetRecord)
                    if (index != -1) {
                        rankRecords[index] = updatedRecord
                    }
                    rankRecords.sortByDescending { it.score }
                }

                navController.navigate(Destinations.MAIN) {
                    popUpTo(Destinations.MAIN) { inclusive = true }
                }
            }


            ResultScreen(
                finalScore = finalScore,
                totalQuestions = totalQuestions,
                sessionQuestions = sessionQuestions,
                onNavigateToMain = onSaveAndNavigate,
                latestIncorrects = latestIncorrects
            )
        }

        // --- 4. 오답 노트 리스트 ---
        composable(Destinations.INCORRECT_NOTE) {
            // 오답 기록 삭제 로직 정의
            val onDeleteRecords: (Set<String>) -> Unit = { sessionIdsToDelete ->
                rankRecords.removeIf { it.sessionId in sessionIdsToDelete } // 랭킹 기록 삭제
                incorrectAnswers.removeIf { it.sessionId in sessionIdsToDelete } // 오답 문제 기록 삭제
            }

            IncorrectNoteScreen(
                rankRecords = rankRecords.sortedByDescending { it.timestamp },
                incorrectAnswers = incorrectAnswers,
                onDeleteRecords = onDeleteRecords,
                onNavigateToDetail = { sessionId ->
                    navController.navigate("note_detail/$sessionId")
                }
            )
        }

        // --- 4-A. 오답 노트 상세 ---
        composable(
            route = Destinations.INCORRECT_NOTE_DETAIL,
            arguments = listOf(navArgument("sessionId") { type = NavType.StringType })
        ) { backStackEntry ->
            val sessionId = backStackEntry.arguments?.getString("sessionId") ?: ""
            val sessionIncorrects = incorrectAnswers.filter { it.sessionId == sessionId }
            NoteDetailScreen(
                sessionIncorrects = sessionIncorrects,
                onBack = { navController.popBackStack() }
            )
        }

        // --- 5. 랭킹 화면 ---
        composable(Destinations.RANKING) {
            RankingScreen(rankRecords = rankRecords.sortedByDescending { it.score })
        }

        // --- 만든 사람 정보 화면 ---
        composable(Destinations.DEVELOPER_INFO) {
            DeveloperInfoScreen(onBack = { navController.popBackStack() })
        }
    }
}