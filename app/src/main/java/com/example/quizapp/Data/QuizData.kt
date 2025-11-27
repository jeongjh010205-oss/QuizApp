package com.example.quizapp.Data

// 퀴즈 문제 모델
data class QuizQuestion(
    val subject: String, // 주제: "영화", "상식", "역사"
    val questionText: String,
    val options: List<String>, // 4지선다
    val correctAnswerIndex: Int // 정답의 인덱스 (0, 1, 2, 3)
)

// 사용자의 오답 기록 모델
data class IncorrectAnswer(
    val question: QuizQuestion,
    val submittedAnswerIndex: Int,
    val quizSessionNumber: Int, // 퀴즈 세션 내 순번 (1-15)
    val sessionId: String,
    val timestamp: Long = System.currentTimeMillis()
)

// 랭킹 기록 모델
data class RankRecord(
    val id: Int,
    val score: Int,
    val date: String,
    val nickname: String,
    val sessionId: String,
    val timestamp: Long = System.currentTimeMillis()
)

// ========= 가상 문제 리스트 (총 45개) =========
val dummyQuestions = listOf(
    // --- 영화 (Movie) 문제 15개 ---
    QuizQuestion("영화", "영화 '기생충'의 감독은 누구입니까?", listOf("박찬욱", "봉준호", "이창동", "김기덕"), 1),
    QuizQuestion("영화", "2009년 개봉작으로, 파란색 외계 종족이 등장하는 제임스 카메론 감독의 영화는?", listOf("터미네이터", "타이타닉", "아바타", "에일리언"), 2),
    QuizQuestion("영화", "마블 시네마틱 유니버스(MCU)의 첫 번째 영화 주인공은?", listOf("스파이더맨", "아이언맨", "헐크", "토르"), 1),
    QuizQuestion("영화", "크리스토퍼 놀란 감독의 작품으로, 꿈속의 꿈을 다루는 영화의 제목은?", listOf("인터스텔라", "다크 나이트", "인셉션", "테넷"), 2),
    QuizQuestion("영화", "배우 톰 행크스가 주인공 '포레스트 검프'를 연기한 영화의 명대사는?", listOf("I'll be back.", "Life is like a box of chocolates.", "May the Force be with you.", "Here's looking at you, kid."), 1),
    QuizQuestion("영화", "디즈니 애니메이션 '겨울왕국'의 주인공 엘사가 부르는 대표곡은?", listOf("A Whole New World", "Let It Go", "How Far I'll Go", "Can You Feel the Love Tonight"), 1),
    QuizQuestion("영화", "SF 명작 중 '우주복'과 'HAL 9000' 컴퓨터가 등장하는 스탠리 큐브릭 감독의 영화는?", listOf("블레이드 러너", "2001 스페이스 오디세이", "매트릭스", "스타워즈"), 1),
    QuizQuestion("영화", "해리 포터 시리즈에서 주인공이 다니는 마법학교의 이름은?", listOf("일버르모니", "덤스트랭", "보바통", "호그와트"), 3),
    QuizQuestion("영화", "'반지의 제왕'에서 절대반지를 파괴하기 위해 떠나는 호빗의 이름은?", listOf("샘", "골룸", "프로도", "피핀"), 2),
    QuizQuestion("영화", "영화 '라라랜드'의 주연 배우 두 명은?", listOf("라이언 고슬링, 엠마 스톤", "레오나르도 디카프리오, 케이트 윈슬렛", "브래드 피트, 안젤리나 졸리", "톰 크루즈, 니콜 키드먼"), 0),
    QuizQuestion("영화", "한국 영화 중 유일하게 칸 영화제 황금종려상을 두 번 받은 감독은?", listOf("홍상수", "봉준호", "임권택", "이창동"), 1),
    QuizQuestion("영화", "영화 '어벤져스: 엔드게임'에서 타노스가 외친 명대사는?", listOf("I am inevitable.", "We have a Hulk.", "I can do this all day.", "Hail Hydra."), 0),
    QuizQuestion("영화", "영화 '타이타닉'에서 침몰하는 배의 뱃머리에서 펼쳐지는 유명한 포즈를 하는 두 주인공의 이름은?", listOf("잭과 로즈", "레오와 케이트", "로미오와 줄리엣", "데이지와 개츠비"), 0),
    QuizQuestion("영화", "2019년에 개봉한 DC 코믹스 기반의 악당 솔로 영화의 제목은?", listOf("배트맨", "조커", "원더우먼", "수어사이드 스쿼드"), 1),
    QuizQuestion("영화", "미야자키 하야오 감독의 '센과 치히로의 행방불명'에서 주인공 치히로가 일하게 되는 목욕탕의 주인은?", listOf("가오나시", "유바바", "하쿠", "보우"), 1),

    // --- 상식 (General Knowledge) 문제 15개 ---
    QuizQuestion("상식", "지구상에서 가장 높은 산은 무엇입니까?", listOf("K2", "킬리만자로", "에베레스트", "후지산"), 2),
    QuizQuestion("상식", "물의 화학 기호는 무엇입니까?", listOf("CO2", "O2", "H2O", "N2"), 2),
    QuizQuestion("상식", "프랑스의 수도는 어디입니까?", listOf("런던", "로마", "베를린", "파리"), 3),
    QuizQuestion("상식", "일반적으로 광속은 초속 몇 킬로미터(km/s)입니까?", listOf("300,000", "150,000", "500,000", "100,000"), 0),
    QuizQuestion("상식", "대한민국의 국화는 무엇입니까?", listOf("장미", "진달래", "무궁화", "해바라기"), 2),
    QuizQuestion("상식", "인간의 몸에서 가장 큰 장기는 무엇입니까?", listOf("폐", "심장", "간", "뇌"), 2),
    QuizQuestion("상식", "태양계의 행성 중 가장 큰 행성은 무엇입니까?", listOf("지구", "화성", "목성", "토성"), 2),
    QuizQuestion("상식", "사계절이 뚜렷하지 않은 지역에서 나타나는 기후는?", listOf("온대 기후", "한대 기후", "열대 기후", "건조 기후"), 2),
    QuizQuestion("상식", "미국 달러 지폐에 등장하는 인물 중 한 명은?", listOf("토마스 에디슨", "벤자민 프랭클린", "아이작 뉴턴", "알베르트 아인슈타인"), 1),
    QuizQuestion("상식", "컴퓨터의 중앙 처리 장치를 뜻하는 약어는?", listOf("RAM", "ROM", "CPU", "GPU"), 2),
    QuizQuestion("상식", "지구 둘레를 최초로 항해한 탐험가는?", listOf("콜럼버스", "마젤란", "바스코 다 가마", "제임스 쿡"), 1),
    QuizQuestion("상식", "피카소가 창시한 것으로 알려진 미술 사조는?", listOf("인상주의", "초현실주의", "입체파", "표현주의"), 2),
    QuizQuestion("상식", "빛의 삼원색(가산 혼합)은 무엇입니까?", listOf("빨강, 파랑, 노랑", "빨강, 초록, 파랑", "청록, 마젠타, 노랑", "검정, 흰색, 회색"), 1),
    QuizQuestion("상식", "세계에서 가장 긴 강은?", listOf("미시시피 강", "양쯔 강", "아마존 강", "나일 강"), 3),
    QuizQuestion("상식", "달걀 한 판은 일반적으로 몇 개로 구성되어 있습니까?", listOf("10개", "15개", "30개", "20개"), 2),

    // --- 역사 (History) 문제 15개 ---
    QuizQuestion("역사", "조선 시대 세종대왕이 창제한 문자는 무엇입니까?", listOf("이두", "향찰", "훈민정음", "구결"), 2),
    QuizQuestion("역사", "제2차 세계 대전이 끝난 해는?", listOf("1939년", "1945년", "1950년", "1918년"), 1),
    QuizQuestion("역사", "고구려를 건국한 왕은 누구입니까?", listOf("근초고왕", "광개토대왕", "주몽", "태조왕"), 2),
    QuizQuestion("역사", "서양 역사에서 중세 시대를 끝내고 근세 시대를 연 문화 운동은?", listOf("산업 혁명", "계몽주의", "르네상스", "종교 개혁"), 2),
    QuizQuestion("역사", "1592년 발발한 조선과 일본 간의 전쟁은?", listOf("병자호란", "임진왜란", "정묘호란", "정유재란"), 1),
    QuizQuestion("역사", "로마 제국의 초대 황제는 누구입니까?", listOf("율리우스 카이사르", "네로", "콘스탄티누스 1세", "아우구스투스"), 3),
    QuizQuestion("역사", "프랑스 대혁명이 시작된 해는?", listOf("1776년", "1789년", "1815년", "1848년"), 1),
    QuizQuestion("역사", "한국의 삼국 중 가장 먼저 멸망한 나라는?", listOf("고구려", "백제", "신라", "가야"), 1),
    QuizQuestion("역사", "고대 이집트의 왕을 칭하는 명칭은?", listOf("황제", "파라오", "술탄", "칼리프"), 1),
    QuizQuestion("역사", "1919년 3월 1일 한국에서 일어난 독립 운동의 이름은?", listOf("갑신정변", "동학농민운동", "3.1 운동", "광주학생운동"), 2),
    QuizQuestion("역사", "영국의 '명예 혁명'이 발생한 세기는?", listOf("16세기", "17세기", "18세기", "19세기"), 1),
    QuizQuestion("역사", "고려 시대의 대표적인 도자기는?", listOf("백자", "청자", "분청사기", "흑유자기"), 1),
    QuizQuestion("역사", "독립운동가 안중근 의사가 처단한 인물은?", listOf("이완용", "이토 히로부미", "김옥균", "박영효"), 1),
    QuizQuestion("역사", "중국을 통일하고 만리장성을 건설한 황제는?", listOf("한 고조", "유방", "진시황제", "당 태종"), 2),
    QuizQuestion("역사", "한국전쟁(6.25 전쟁)이 발발한 연도는?", listOf("1945년", "1950년", "1953년", "1960년"), 1)
)