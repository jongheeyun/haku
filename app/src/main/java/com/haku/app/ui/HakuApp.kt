package com.haku.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.haku.app.data.KanaRepository
import com.haku.app.ui.screens.CharacterPracticeScreen
import com.haku.app.ui.screens.KanaHubScreen
import com.haku.app.ui.screens.KanaQuizScreen
import com.haku.app.ui.screens.PracticeNotebookScreen
import com.haku.app.ui.screens.RoadmapScreen
import com.haku.app.ui.screens.VocabHubScreen
import com.haku.app.ui.screens.VocabQuizScreen
import com.haku.app.ui.screens.VocabStudyScreen

private enum class TopTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    KANA("tab_kana", "문자 공부", Icons.Rounded.Translate),
    VOCAB("tab_vocab", "단어 공부", Icons.AutoMirrored.Rounded.MenuBook),
    NOTEBOOK("tab_notebook", "연습장", Icons.Rounded.EditNote),
    ROADMAP("tab_roadmap", "로드맵", Icons.Rounded.Map)
}

private const val ROUTE_LESSON_PRACTICE = "lesson/{lessonId}"
private const val ROUTE_CHAR_PRACTICE = "char/{charId}"
private const val ROUTE_QUIZ = "quiz"
private const val ROUTE_VOCAB_UNIT = "vocab/unit/{unitId}"
private const val ROUTE_VOCAB_QUIZ_STEP = "vocab/quiz/step/{stepId}"
private const val ROUTE_VOCAB_QUIZ_UNIT = "vocab/quiz/unit/{unitId}"
private const val ROUTE_VOCAB_QUIZ_DUE = "vocab/quiz/due"

@Composable
fun HakuApp(
    viewModel: HakuViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = TopTab.entries.any { it.route == currentRoute }

    fun navigateToTopTab(tab: TopTab) {
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    TopTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = { navigateToTopTab(tab) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopTab.KANA.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(TopTab.KANA.route) {
                KanaHubScreen(
                    uiState = uiState,
                    onSelectScript = viewModel::selectScript,
                    onOpenLesson = { lesson ->
                        navController.navigate("lesson/${lesson.id}")
                    },
                    onOpenCharacter = { ch ->
                        navController.navigate("char/${ch.id}")
                    },
                    onOpenQuiz = {
                        navController.navigate(ROUTE_QUIZ)
                    },
                    onSpeak = { text -> viewModel.speak(text, slow = false) }
                )
            }

            composable(TopTab.VOCAB.route) {
                VocabHubScreen(
                    uiState = uiState,
                    onSelectStep = viewModel::selectVocabStep,
                    onOpenUnit = { unit ->
                        navController.navigate("vocab/unit/${unit.id}")
                    },
                    onOpenStepQuiz = { stepId ->
                        navController.navigate("vocab/quiz/step/$stepId")
                    },
                    onOpenDueReviewQuiz = {
                        navController.navigate(ROUTE_VOCAB_QUIZ_DUE)
                    },
                    onUpdateVocabPrefs = viewModel::updateVocabPreferences
                )
            }

            composable(TopTab.NOTEBOOK.route) {
                PracticeNotebookScreen(
                    uiState = uiState,
                    onSelectWord = viewModel::selectNotebookWord,
                    onSetCustomWord = { custom -> viewModel.setCustomNotebookTarget(custom) },
                    onSpeak = viewModel::speak,
                    onUpdateStylusPrefs = viewModel::updateStylusPreferences
                )
            }

            composable(TopTab.ROADMAP.route) {
                RoadmapScreen(
                    uiState = uiState,
                    onGoToKanaStudy = { navigateToTopTab(TopTab.KANA) },
                    onGoToVocabStudy = { navigateToTopTab(TopTab.VOCAB) },
                    onUpdateStylusPrefs = viewModel::updateStylusPreferences
                )
            }

            composable(
                route = ROUTE_LESSON_PRACTICE,
                arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
            ) { entry ->
                val lessonId = entry.arguments?.getString("lessonId")
                val lesson = KanaRepository.lessons.find { it.id == lessonId }
                val chars = lesson?.characterIds?.mapNotNull { KanaRepository.getById(it) }.orEmpty()
                CharacterPracticeScreen(
                    characters = chars,
                    initialIndex = 0,
                    headerTitle = lesson?.title ?: "문자 따라쓰기",
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onSpeak = viewModel::speak,
                    onRecordPractice = viewModel::recordWritingPractice,
                    onToggleMastered = viewModel::toggleMastered,
                    onUpdateStylusPrefs = viewModel::updateStylusPreferences,
                    onStylusDetected = viewModel::onStylusDetected,
                    onPracticeWordInNotebook = { jp, kr, mean ->
                        viewModel.setCustomNotebookTarget(
                            japanese = jp,
                            koreanReading = kr,
                            meaning = mean,
                            tip = "방금 공부한 문자가 들어간 단어를 S펜으로 연습해보세요!"
                        )
                        navigateToTopTab(TopTab.NOTEBOOK)
                    }
                )
            }

            composable(
                route = ROUTE_CHAR_PRACTICE,
                arguments = listOf(navArgument("charId") { type = NavType.StringType })
            ) { entry ->
                val charId = entry.arguments?.getString("charId")
                val target = charId?.let { KanaRepository.getById(it) }
                val group = if (target != null) {
                    KanaRepository.getByScript(target.script, target.category)
                } else {
                    emptyList()
                }
                val startIndex = group.indexOfFirst { it.id == charId }.coerceAtLeast(0)
                CharacterPracticeScreen(
                    characters = group,
                    initialIndex = startIndex,
                    headerTitle = target?.let { "${it.script.koreanName} 따라쓰기" } ?: "문자 따라쓰기",
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onSpeak = viewModel::speak,
                    onRecordPractice = viewModel::recordWritingPractice,
                    onToggleMastered = viewModel::toggleMastered,
                    onUpdateStylusPrefs = viewModel::updateStylusPreferences,
                    onStylusDetected = viewModel::onStylusDetected,
                    onPracticeWordInNotebook = { jp, kr, mean ->
                        viewModel.setCustomNotebookTarget(
                            japanese = jp,
                            koreanReading = kr,
                            meaning = mean,
                            tip = "방금 공부한 문자가 들어간 단어를 S펜으로 연습해보세요!"
                        )
                        navigateToTopTab(TopTab.NOTEBOOK)
                    }
                )
            }

            composable(ROUTE_QUIZ) {
                KanaQuizScreen(
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onSpeak = viewModel::speak,
                    onRecordQuizResult = viewModel::recordQuizResult,
                    onOpenCharacterPractice = { ch ->
                        navController.navigate("char/${ch.id}")
                    }
                )
            }

            composable(
                route = ROUTE_VOCAB_UNIT,
                arguments = listOf(navArgument("unitId") { type = NavType.StringType })
            ) { entry ->
                val unitId = entry.arguments?.getString("unitId").orEmpty()
                val unit = viewModel.getVocabUnit(unitId)
                if (unit != null) {
                    VocabStudyScreen(
                        unit = unit,
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onSpeak = viewModel::speak,
                        onRecordWritePractice = viewModel::recordVocabWritePractice,
                        onToggleMastered = viewModel::toggleVocabMastered,
                        onUpdateVocabPrefs = viewModel::updateVocabPreferences,
                        onUpdateStylusPrefs = viewModel::updateStylusPreferences,
                        onOpenUnitQuiz = {
                            navController.navigate("vocab/quiz/unit/${unit.id}")
                        },
                        onOpenInFullNotebook = { jp, kr, mean, tip ->
                            viewModel.setCustomNotebookTarget(jp, kr, mean, tip)
                            navigateToTopTab(TopTab.NOTEBOOK)
                        }
                    )
                }
            }

            composable(
                route = ROUTE_VOCAB_QUIZ_STEP,
                arguments = listOf(navArgument("stepId") { type = NavType.StringType })
            ) { entry ->
                val stepId = entry.arguments?.getString("stepId").orEmpty()
                val step = viewModel.getVocabStep(stepId)
                VocabQuizScreen(
                    title = step?.let { "${it.title} 퀴즈" } ?: "단어 퀴즈",
                    pool = step?.allWords.orEmpty(),
                    distractorSource = viewModel.allAvailableVocabWords(),
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onSpeak = viewModel::speak,
                    onRecordQuizAnswer = viewModel::recordVocabQuizAnswer,
                    onUpdateVocabPrefs = viewModel::updateVocabPreferences
                )
            }

            composable(
                route = ROUTE_VOCAB_QUIZ_UNIT,
                arguments = listOf(navArgument("unitId") { type = NavType.StringType })
            ) { entry ->
                val unitId = entry.arguments?.getString("unitId").orEmpty()
                val unit = viewModel.getVocabUnit(unitId)
                VocabQuizScreen(
                    title = unit?.let { "유닛 ${it.unitNumber} · ${it.title} 퀴즈" } ?: "유닛 퀴즈",
                    pool = unit?.words.orEmpty(),
                    distractorSource = viewModel.allAvailableVocabWords(),
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onSpeak = viewModel::speak,
                    onRecordQuizAnswer = viewModel::recordVocabQuizAnswer,
                    onUpdateVocabPrefs = viewModel::updateVocabPreferences
                )
            }

            composable(ROUTE_VOCAB_QUIZ_DUE) {
                VocabQuizScreen(
                    title = "오늘 복습할 단어",
                    pool = uiState.dueReviewWords(),
                    distractorSource = viewModel.allAvailableVocabWords(),
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onSpeak = viewModel::speak,
                    onRecordQuizAnswer = viewModel::recordVocabQuizAnswer,
                    onUpdateVocabPrefs = viewModel::updateVocabPreferences
                )
            }
        }
    }
}
