package com.haku.app.data

object KanaRepository {

    val allCharacters: List<KanaCharacter> =
        HiraganaData.seion +
            HiraganaData.dakuonAndHandakuon +
            KatakanaData.seion +
            KatakanaData.dakuonAndHandakuon

    private val byId: Map<String, KanaCharacter> = allCharacters.associateBy { it.id }

    fun getById(id: String): KanaCharacter? = byId[id]

    fun getByScript(script: KanaScript, category: KanaCategory? = null): List<KanaCharacter> =
        allCharacters.filter { ch ->
            ch.script == script && (category == null || ch.category == category)
        }

    fun getRows(script: KanaScript, includeDakuten: Boolean): List<Pair<String, List<KanaCharacter>>> {
        val filtered = allCharacters.filter { ch ->
            ch.script == script && if (includeDakuten) {
                ch.category != KanaCategory.SEION
            } else {
                ch.category == KanaCategory.SEION
            }
        }
        return filtered.groupBy { it.rowLabel }.entries.map { it.key to it.value }
    }

    val lessons: List<KanaLesson> = listOf(
        // Hiragana Seion (10 lessons)
        KanaLesson("l_h_a", 1, "あ행 · 기본 모음 5자", "あ い う え お — 일본어 발음의 시작", KanaScript.HIRAGANA, KanaCategory.SEION, listOf("h_a", "h_i", "h_u", "h_e", "h_o")),
        KanaLesson("l_h_ka", 2, "か행 · 카키쿠케코", "か き く け こ — 깔끔하게 꺾어 쓰기", KanaScript.HIRAGANA, KanaCategory.SEION, listOf("h_ka", "h_ki", "h_ku", "h_ke", "h_ko")),
        KanaLesson("l_h_sa", 3, "さ행 · 사시스세소", "さ し す せ そ — 곡선 감각 익히기", KanaScript.HIRAGANA, KanaCategory.SEION, listOf("h_sa", "h_shi", "h_su", "h_se", "h_so")),
        KanaLesson("l_h_ta", 4, "た행 · 타치츠테토", "た ち つ て と — 치·츠 발음 주의!", KanaScript.HIRAGANA, KanaCategory.SEION, listOf("h_ta", "h_chi", "h_tsu", "h_te", "h_to")),
        KanaLesson("l_h_na", 5, "な행 · 나니누네노", "な に ぬ ね の — 동그란 매듭 연습", KanaScript.HIRAGANA, KanaCategory.SEION, listOf("h_na", "h_ni", "h_nu", "h_ne", "h_no")),
        KanaLesson("l_h_ha", 6, "は행 · 하히후헤호", "は ひ ふ へ ほ — 부드러운 ふ 발음", KanaScript.HIRAGANA, KanaCategory.SEION, listOf("h_ha", "h_hi", "h_fu", "h_he", "h_ho")),
        KanaLesson("l_h_ma", 7, "ま행 · 마미무메모", "ま み む め も — ぬ와 め 구분하기", KanaScript.HIRAGANA, KanaCategory.SEION, listOf("h_ma", "h_mi", "h_mu", "h_me", "h_mo")),
        KanaLesson("l_h_ya", 8, "や행 · 야유요", "や ゆ よ — 3글자만 외우면 끝!", KanaScript.HIRAGANA, KanaCategory.SEION, listOf("h_ya", "h_yu", "h_yo")),
        KanaLesson("l_h_ra", 9, "ら행 · 라리루레로", "ら り る れ ろ — る와 ろ 구분하기", KanaScript.HIRAGANA, KanaCategory.SEION, listOf("h_ra", "h_ri", "h_ru", "h_re", "h_ro")),
        KanaLesson("l_h_wa", 10, "わ행·ん · 마지막 3자", "わ を ん — 히라가나 기본 46자 완성!", KanaScript.HIRAGANA, KanaCategory.SEION, listOf("h_wa", "h_wo", "h_n")),

        // Hiragana Dakuon & Handakuon (3 lessons)
        KanaLesson("l_h_gaza", 11, "탁음 ① · が행·ざ행", "か·さ행에 탁점(゛)을 찍어 가·자 소리 내기", KanaScript.HIRAGANA, KanaCategory.DAKUON, listOf("h_ga", "h_gi", "h_gu", "h_ge", "h_go", "h_za", "h_ji", "h_zu", "h_ze", "h_zo")),
        KanaLesson("l_h_daba", 12, "탁음 ② · だ행·ば행", "た·は행에 탁점(゛)을 찍어 다·바 소리 내기", KanaScript.HIRAGANA, KanaCategory.DAKUON, listOf("h_da", "h_di", "h_du", "h_de", "h_do", "h_ba", "h_bi", "h_bu", "h_be", "h_bo")),
        KanaLesson("l_h_pa", 13, "반탁음 · ぱ행", "は행에 동그라미(゜)를 붙여 파피푸페포", KanaScript.HIRAGANA, KanaCategory.HANDAKUON, listOf("h_pa", "h_pi", "h_pu", "h_pe", "h_po")),

        // Katakana Seion (10 lessons)
        KanaLesson("l_k_a", 1, "ア행 · 가타가나 모음", "ア イ ウ エ オ — 직선으로 또렷하게", KanaScript.KATAKANA, KanaCategory.SEION, listOf("k_a", "k_i", "k_u", "k_e", "k_o")),
        KanaLesson("l_k_ka", 2, "カ행 · 카키쿠케코", "カ キ ク ケ コ — 커피(コーヒー) 읽기 시작!", KanaScript.KATAKANA, KanaCategory.SEION, listOf("k_ka", "k_ki", "k_ku", "k_ke", "k_ko")),
        KanaLesson("l_k_sa", 3, "サ행 · 사시스세소", "サ シ ス セ ソ — シ와 ソ 획 방향 주의", KanaScript.KATAKANA, KanaCategory.SEION, listOf("k_sa", "k_shi", "k_su", "k_se", "k_so")),
        KanaLesson("l_k_ta", 4, "タ행 · 타치츠테토", "タ チ ツ テ ト — シ와 ツ 완벽 구분!", KanaScript.KATAKANA, KanaCategory.SEION, listOf("k_ta", "k_chi", "k_tsu", "k_te", "k_to")),
        KanaLesson("l_k_na", 5, "ナ행 · 나니누네노", "ナ ニ ヌ ネ ノ — 노트(ノート) 써보기", KanaScript.KATAKANA, KanaCategory.SEION, listOf("k_na", "k_ni", "k_nu", "k_ne", "k_no")),
        KanaLesson("l_k_ha", 6, "ハ행 · 하히후헤호", "ハ ヒ フ ヘ ホ — 호텔(ホテル) 써보기", KanaScript.KATAKANA, KanaCategory.SEION, listOf("k_ha", "k_hi", "k_fu", "k_he", "k_ho")),
        KanaLesson("l_k_ma", 7, "マ행 · 마미무메모", "マ ミ ム メ モ — 메모(メモ)와 밀크", KanaScript.KATAKANA, KanaCategory.SEION, listOf("k_ma", "k_mi", "k_mu", "k_me", "k_mo")),
        KanaLesson("l_k_ya", 8, "ヤ행 · 야유요", "ヤ ユ ヨ — 간단하게 3글자 완성", KanaScript.KATAKANA, KanaCategory.SEION, listOf("k_ya", "k_yu", "k_yo")),
        KanaLesson("l_k_ra", 9, "ラ행 · 라리루레로", "ラ リ ル レ ロ — 라멘·레몬·로봇", KanaScript.KATAKANA, KanaCategory.SEION, listOf("k_ra", "k_ri", "k_ru", "k_re", "k_ro")),
        KanaLesson("l_k_wa", 10, "ワ행·ン · 마지막 3자", "ワ ヲ ン — ソ와 ン 구분으로 46자 완성!", KanaScript.KATAKANA, KanaCategory.SEION, listOf("k_wa", "k_wo", "k_n")),

        // Katakana Dakuon & Handakuon (3 lessons)
        KanaLesson("l_k_gaza", 11, "탁음 ① · ガ행·ザ행", "기타(ギター)·주스(ジュース) 읽기", KanaScript.KATAKANA, KanaCategory.DAKUON, listOf("k_ga", "k_gi", "k_gu", "k_ge", "k_go", "k_za", "k_ji", "k_zu", "k_ze", "k_zo")),
        KanaLesson("l_k_daba", 12, "탁음 ② · ダ행·バ행", "데이터(データ)·버스(バス) 읽기", KanaScript.KATAKANA, KanaCategory.DAKUON, listOf("k_da", "k_di", "k_du", "k_de", "k_do", "k_ba", "k_bi", "k_bu", "k_be", "k_bo")),
        KanaLesson("l_k_pa", 13, "반탁음 · パ행", "피아노(ピアノ)·펜(ペン) 읽기", KanaScript.KATAKANA, KanaCategory.HANDAKUON, listOf("k_pa", "k_pi", "k_pu", "k_pe", "k_po"))
    )

    fun lessonsForScript(script: KanaScript): List<KanaLesson> =
        lessons.filter { it.script == script }

    val starterPracticeWords: List<PracticeWord> = listOf(
        // 히라가나 모음(あ행)만으로 읽고 쓰는 첫 단어들!
        PracticeWord("w_ai", "あい", "아이", "사랑", KanaScript.HIRAGANA, "あ행만으로", "あ(아) + い(이) 두 글자만 배워도 바로 쓸 수 있는 단어예요!"),
        PracticeWord("w_ue", "うえ", "우에", "위", KanaScript.HIRAGANA, "あ행만으로", "う(우) + え(에)"),
        PracticeWord("w_ao", "あお", "아오", "파랑", KanaScript.HIRAGANA, "あ행만으로", "あ와 お를 나란히 써보며 점 유무를 비교해보세요."),
        PracticeWord("w_ie", "いえ", "이에", "집", KanaScript.HIRAGANA, "あ행만으로", "い(이) + え(에)"),
        // か·さ·た행 기초 단어
        PracticeWord("w_aka", "あか", "아카", "빨강", KanaScript.HIRAGANA, "か행까지", "あ(아) + か(카)"),
        PracticeWord("w_eki", "えき", "에키", "역(지하철역)", KanaScript.HIRAGANA, "か행까지", "일본 여행에서 가장 많이 보는 단어 중 하나예요."),
        PracticeWord("w_sushi", "すし", "스시", "초밥", KanaScript.HIRAGANA, "さ행까지", "す(스)의 작은 고리와 し(시)의 긴 곡선을 연습해요."),
        PracticeWord("w_kasa", "かさ", "카사", "우산", KanaScript.HIRAGANA, "さ행까지", "か(카) + さ(사)"),
        PracticeWord("w_tsuki", "つき", "츠키", "달", KanaScript.HIRAGANA, "た행까지", "つ(츠) + き(키)"),
        // 일상 기초 단어 (히라가나)
        PracticeWord("w_neko", "ねこ", "네코", "고양이", KanaScript.HIRAGANA, "일상 기초", "ね(네) 끝의 고양이 꼬리 매듭을 꼭 그려주세요."),
        PracticeWord("w_inu", "いぬ", "이누", "강아지", KanaScript.HIRAGANA, "일상 기초", "ぬ(누)의 끝 매듭을 연습하기 좋은 단어예요."),
        PracticeWord("w_sakura", "さくら", "사쿠라", "벚꽃", KanaScript.HIRAGANA, "일상 기초", "さ + く + ら 3글자 밸런스를 맞춰 써보세요."),
        PracticeWord("w_yama", "やま", "야마", "산", KanaScript.HIRAGANA, "일상 기초", "や(야) + ま(마)"),
        PracticeWord("w_nihon", "にほん", "니혼", "일본", KanaScript.HIRAGANA, "일상 기초", "に + ほ + ん — 받침 ん까지 연습!"),
        PracticeWord("w_ohayou", "おはよう", "오하요오", "안녕 (아침 인사)", KanaScript.HIRAGANA, "첫 인사말", "일본어에서 가장 먼저 쓰는 따뜻한 아침 인사예요."),
        PracticeWord("w_arigatou", "ありがとう", "아리가토오", "고맙습니다", KanaScript.HIRAGANA, "첫 인사말", "탁음 が가 들어간 대표적인 감사 인사예요."),
        // 가타가나 친숙한 외래어
        PracticeWord("w_k_ais", "アイス", "아이스", "아이스크림", KanaScript.KATAKANA, "가타가나 입문", "ア + イ + ス — 직선 획을 시원하게 그어보세요."),
        PracticeWord("w_k_kamera", "カメラ", "카메라", "카메라", KanaScript.KATAKANA, "가타가나 입문", "カ + メ + ラ — 한국어 발음과 똑같아서 읽기 쉬워요."),
        PracticeWord("w_k_kohi", "コーヒー", "코오히이", "커피", KanaScript.KATAKANA, "장음(ー) 연습", "가타가나의 'ー'는 앞 모음을 길게 늘려 읽는 장음 기호예요."),
        PracticeWord("w_k_tomato", "トマト", "토마토", "토마토", KanaScript.KATAKANA, "가타가나 입문", "ト + マ + ト"),
        PracticeWord("w_k_noto", "ノート", "노오토", "노트 / 연습장", KanaScript.KATAKANA, "장음(ー) 연습", "ノ + ー + ト"),
        PracticeWord("w_k_pen", "ペン", "펜", "펜 (S펜!)", KanaScript.KATAKANA, "반탁음 연습", "ペ(페) + ン(받침 ㄴ) — S펜으로 직접 써보세요!"),
        PracticeWord("w_k_ramen", "ラーメン", "라아멘", "라멘", KanaScript.KATAKANA, "가타가나 일상", "ラ + ー + メ + ン"),
        PracticeWord("w_k_hoteru", "ホテル", "호테루", "호텔", KanaScript.KATAKANA, "가타가나 일상", "ホ + テ + ル")
    )

    val beginnerRuleTips: List<KanaRuleTip> = listOf(
        KanaRuleTip(
            title = "탁음 (゛) 과 반탁음 (゜)",
            example = "か(카)→が(가) · は(하)→ば(바)→ぱ(파)",
            description = "기본 글자 오른쪽 위에 점 두 개(゛)를 붙이면 탁한 소리, 동그라미(゜)를 붙이면 ㅍ 소리가 나요. 새 글자를 외우는 게 아니라 기호만 더하면 돼요!"
        ),
        KanaRuleTip(
            title = "요음 (작은 ゃ · ゅ · ょ)",
            example = "き + ゃ = きゃ(캬) · し + ょ = しょ(쇼)",
            description = "い단 글자(き, し, ち, に 등) 뒤에 작은 ゃ·ゅ·ょ를 붙이면 두 글자를 합쳐 한 박자로 부드럽게 읽어요."
        ),
        KanaRuleTip(
            title = "촉음 (작은 っ · ッ)",
            example = "きって(킷테 · 우표) · ベッド(벳도 · 침대)",
            description = "작은 っ(ツ)는 '츠'라고 읽지 않고, 한국어의 받침(ㅅ/ㄱ/ㅂ 등)처럼 잠깐 숨을 멈추며 한 박자 쉬어줘요."
        ),
        KanaRuleTip(
            title = "장음 (길게 빼기 · ー)",
            example = "コーヒー(코오히이) · おかあさん(오카아상)",
            description = "가타가나에서는 가로선(ー)으로, 히라가나에서는 모음(あ·い·う·え·お)을 한 번 더 써서 소리를 한 박자 길게 늘려요."
        )
    )

    val learningRoadmap: List<RoadmapStage> = listOf(
        RoadmapStage(
            id = "stage_kana",
            stepNumber = 1,
            title = "1단계 · 문자 공부 (히라가나 · 가타가나)",
            subtitle = "읽고, 듣고, S펜으로 직접 따라 쓰며 50음도 완전 정복",
            details = listOf(
                "행별 단계 학습 + 연상 암기 팁",
                "획순 애니메이션 & S펜 필압 따라쓰기",
                "원고지 연습장 & 듣기·쓰기 퀴즈"
            ),
            status = LearningStageStatus.ACTIVE
        ),
        RoadmapStage(
            id = "stage_grammar",
            stepNumber = 2,
            title = "2단계 · 문법 공부",
            subtitle = "조사(は·が·を), 형용사, 동사 변형을 쉬운 예문으로",
            details = listOf(
                "초급 핵심 문형 단계별 해설",
                "예문 따라 쓰며 어순 체득하기",
                "빈칸 채우기 & 문장 조합 연습"
            ),
            status = LearningStageStatus.UPCOMING
        ),
        RoadmapStage(
            id = "stage_vocab",
            stepNumber = 3,
            title = "3단계 · 단어 공부 (Step 0~1 · 350단어)",
            subtitle = "가나 입문 100단어 + 왕초보 필수 250단어, 한자 후리가나 & S펜 필기",
            details = listOf(
                "Step 0 가나 입문(100) + Step 1 왕초보 필수(250) 수록",
                "한자 + 후리가나 표시 및 원터치 후리가나 숨기기",
                "S펜 단어 따라쓰기 & 망각곡선 자동 복습 퀴즈"
            ),
            status = LearningStageStatus.ACTIVE
        ),
        RoadmapStage(
            id = "stage_conversation",
            stepNumber = 4,
            title = "4단계 · 회화 공부 (읽기 · 듣기 · 쓰기 · 말하기)",
            subtitle = "여행·일상 실전 상황별 4대 영역 통합 훈련",
            details = listOf(
                "상황별 대화문 읽기 & 원어민 속도별 듣기",
                "S펜 받아쓰기 & 핵심 표현 필사",
                "마이크 음성 인식 쉐도잉 말하기"
            ),
            status = LearningStageStatus.UPCOMING
        )
    )
}
