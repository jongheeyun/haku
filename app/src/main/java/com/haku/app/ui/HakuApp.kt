package com.haku.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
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

private enum class TopTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    KANA("tab_kana", "문자 공부", Icons.Rounded.Translate),
    NOTEBOOK("tab_notebook", "연습장", Icons.Rounded.EditNote),
    ROADMAP("tab_roadmap", "로드맵", Icons.Rounded.Map)
}

private const val ROUTE_LESSON_PRACTICE = "lesson/{lessonId}"
private const val ROUTE_CHAR_PRACTICE = "char/{charId}"
private const val ROUTE_QUIZ = "quiz"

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
        }
    }
}
