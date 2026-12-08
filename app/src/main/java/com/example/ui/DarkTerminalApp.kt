package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.ui.components.BottomNavTab
import com.example.ui.components.DarkTerminalBackground
import com.example.ui.components.DarkTerminalBottomBar
import com.example.ui.screens.*
import com.example.ui.theme.DarkTerminalTheme
import com.example.ui.theme.LocalDarkTerminalPalette
import kotlinx.coroutines.launch

object Routes {
    const val HOME = "home"
    const val TUTORIALS = "tutorials"
    const val TUTORIAL_DETAIL = "tutorial_detail/{tutorialId}"
    const val LESSON_PLAYER = "lesson_player/{tutorialId}"
    const val TOOLS = "tools"
    const val TOOL_DETAIL = "tool_detail/{toolId}"
    const val CYBER_SECURITY = "cyber_security"
    const val CYBER_TOPIC = "cyber_topic/{topicId}"
    const val DOWNLOADS = "downloads"
    const val COMMUNITY = "community"
    const val ABOUT = "about"
    const val SEARCH = "search"
    const val SETTINGS = "settings"
    const val HELP = "help"
    const val ADMIN_PANEL = "admin_panel"

    fun tutorialDetail(id: String) = "tutorial_detail/$id"
    fun lessonPlayer(id: String) = "lesson_player/$id"
    fun toolDetail(id: String) = "tool_detail/$id"
    fun cyberTopic(id: String) = "cyber_topic/$id"
}

@Composable
fun DarkTerminalApp(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DarkTerminalTheme(themeMode = uiState.settings.themeMode) {
        val p = LocalDarkTerminalPalette.current
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route ?: Routes.HOME

        val drawerState = rememberDrawerState(DrawerValue.Closed)
        val scope = rememberCoroutineScope()
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(uiState.statusMessage) {
            uiState.statusMessage?.let { msg ->
                snackbarHostState.showSnackbar(msg)
                viewModel.clearStatusMessage()
            }
        }

        LaunchedEffect(currentRoute) {
            viewModel.trackScreen(currentRoute)
        }

        val navigateTopLevel: (String) -> Unit = { route ->
            navController.navigate(route) {
                popUpTo(Routes.HOME) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        val showBottomBar = currentRoute in setOf(
            Routes.HOME,
            Routes.TUTORIALS,
            Routes.TUTORIAL_DETAIL,
            Routes.TOOLS,
            Routes.TOOL_DETAIL,
            Routes.CYBER_SECURITY,
            Routes.CYBER_TOPIC,
            Routes.DOWNLOADS,
            Routes.COMMUNITY,
            Routes.ABOUT
        )

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = p.surface,
                    drawerContentColor = p.textPrimary,
                    modifier = Modifier.widthIn(max = 300.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_dark_terminal_emblem),
                                contentDescription = "Dark Terminal logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, p.neonPrimary, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("DARK TERMINAL", style = MaterialTheme.typography.titleMedium, color = p.neonPrimary)
                                Text("Learn • Code • Hack • Secure", style = MaterialTheme.typography.labelSmall, color = p.textSecondary)
                            }
                        }

                        HorizontalDivider(color = p.borderMuted, modifier = Modifier.padding(vertical = 8.dp))

                        DrawerNavItem("Home", Icons.Filled.Home, currentRoute == Routes.HOME) {
                            scope.launch { drawerState.close() }
                            navigateTopLevel(Routes.HOME)
                        }
                        DrawerNavItem("Tutorials & Guides", Icons.Filled.MenuBook, currentRoute == Routes.TUTORIALS) {
                            scope.launch { drawerState.close() }
                            navigateTopLevel(Routes.TUTORIALS)
                        }
                        DrawerNavItem("Powerful Tools", Icons.Filled.Build, currentRoute == Routes.TOOLS) {
                            scope.launch { drawerState.close() }
                            navigateTopLevel(Routes.TOOLS)
                        }
                        DrawerNavItem("Cyber Security", Icons.Filled.Shield, currentRoute == Routes.CYBER_SECURITY) {
                            scope.launch { drawerState.close() }
                            navigateTopLevel(Routes.CYBER_SECURITY)
                        }
                        DrawerNavItem("Downloads", Icons.Filled.Download, currentRoute == Routes.DOWNLOADS) {
                            scope.launch { drawerState.close() }
                            navigateTopLevel(Routes.DOWNLOADS)
                        }
                        DrawerNavItem("Community", Icons.Filled.Groups, currentRoute == Routes.COMMUNITY) {
                            scope.launch { drawerState.close() }
                            navigateTopLevel(Routes.COMMUNITY)
                        }

                        HorizontalDivider(color = p.borderMuted, modifier = Modifier.padding(vertical = 8.dp))

                        DrawerNavItem(
                            label = "Admin Panel & Analytics",
                            icon = Icons.Filled.AdminPanelSettings,
                            selected = currentRoute == Routes.ADMIN_PANEL,
                            testTag = "drawer_admin_panel"
                        ) {
                            scope.launch { drawerState.close() }
                            navController.navigate(Routes.ADMIN_PANEL) { launchSingleTop = true }
                        }
                        DrawerNavItem("Search", Icons.Filled.Search, currentRoute == Routes.SEARCH) {
                            scope.launch { drawerState.close() }
                            navController.navigate(Routes.SEARCH) { launchSingleTop = true }
                        }
                        DrawerNavItem("Settings", Icons.Filled.Settings, currentRoute == Routes.SETTINGS) {
                            scope.launch { drawerState.close() }
                            navController.navigate(Routes.SETTINGS) { launchSingleTop = true }
                        }
                        DrawerNavItem("About", Icons.Filled.Info, currentRoute == Routes.ABOUT) {
                            scope.launch { drawerState.close() }
                            navigateTopLevel(Routes.ABOUT)
                        }
                        DrawerNavItem("Help & Lab Guide", Icons.Filled.HelpOutline, currentRoute == Routes.HELP) {
                            scope.launch { drawerState.close() }
                            navController.navigate(Routes.HELP) { launchSingleTop = true }
                        }
                    }
                }
            }
        ) {
            DarkTerminalBackground {
                Box(modifier = Modifier.fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                uiState = uiState,
                                onOpenMenu = { scope.launch { drawerState.open() } },
                                onOpenSearch = { navController.navigate(Routes.SEARCH) },
                                onToggleTheme = { viewModel.cycleTheme() },
                                onGetStarted = { navigateTopLevel(Routes.TUTORIALS) },
                                onViewAllTutorials = { navigateTopLevel(Routes.TUTORIALS) },
                                onOpenTutorial = { tut ->
                                    viewModel.trackTutorialOpened(tut)
                                    navController.navigate(Routes.tutorialDetail(tut.id))
                                },
                                onViewAllTools = { navigateTopLevel(Routes.TOOLS) },
                                onOpenTool = { tool ->
                                    viewModel.selectTool(tool)
                                    navController.navigate(Routes.toolDetail(tool.id))
                                },
                                onOpenCyberSecurity = { navigateTopLevel(Routes.CYBER_SECURITY) },
                                onOpenLinuxHandbook = {
                                    val linuxTut = uiState.tutorials.firstOrNull { it.id == "linux_handbook" }
                                        ?: uiState.tutorials.firstOrNull { it.category == "Linux" }
                                    if (linuxTut != null) {
                                        viewModel.trackTutorialOpened(linuxTut)
                                        navController.navigate(Routes.tutorialDetail(linuxTut.id))
                                    } else {
                                        navigateTopLevel(Routes.TUTORIALS)
                                    }
                                },
                                onOpenDownloads = { navigateTopLevel(Routes.DOWNLOADS) },
                                onOpenCommunity = { navigateTopLevel(Routes.COMMUNITY) }
                            )
                        }

                        composable(Routes.TUTORIALS) {
                            TutorialsListScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onOpenSearch = { navController.navigate(Routes.SEARCH) },
                                onSelectFilter = viewModel::setTutorialFilter,
                                onOpenTutorial = { tut ->
                                    viewModel.trackTutorialOpened(tut)
                                    navController.navigate(Routes.tutorialDetail(tut.id))
                                }
                            )
                        }

                        composable(
                            route = Routes.TUTORIAL_DETAIL,
                            arguments = listOf(navArgument("tutorialId") { type = NavType.StringType })
                        ) { backStack ->
                            val tid = backStack.arguments?.getString("tutorialId").orEmpty()
                            val tut = uiState.tutorials.firstOrNull { it.id == tid }
                            TutorialDetailScreen(
                                tutorial = tut,
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onStartTutorial = { t -> navController.navigate(Routes.lessonPlayer(t.id)) },
                                onToggleBookmark = { t ->
                                    viewModel.toggleBookmark("TUTORIAL", t.id, t.title)
                                },
                                onViewAllTutorials = { navigateTopLevel(Routes.TUTORIALS) },
                                onOpenRelatedTutorial = { rel ->
                                    viewModel.trackTutorialOpened(rel)
                                    navController.navigate(Routes.tutorialDetail(rel.id))
                                }
                            )
                        }

                        composable(
                            route = Routes.LESSON_PLAYER,
                            arguments = listOf(navArgument("tutorialId") { type = NavType.StringType })
                        ) { backStack ->
                            val tid = backStack.arguments?.getString("tutorialId").orEmpty()
                            val tut = uiState.tutorials.firstOrNull { it.id == tid }
                            val tutLessons = uiState.lessons.filter { it.tutorialId == tid }.sortedBy { it.orderIndex }
                            val tutQuestions = uiState.quizQuestions.filter { it.tutorialId == tid }
                            LessonPlayerScreen(
                                tutorial = tut,
                                lessons = tutLessons,
                                questions = tutQuestions,
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onMarkLessonComplete = viewModel::markLessonCompleted,
                                onSaveNote = viewModel::saveNote,
                                onDeleteNote = viewModel::deleteNote,
                                onSubmitQuiz = viewModel::submitQuiz,
                                onConfirmLabAuth = { viewModel.setLabAuthorizationConfirmed(true) }
                            )
                        }

                        composable(Routes.TOOLS) {
                            ToolsHubScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onOpenSearch = { navController.navigate(Routes.SEARCH) },
                                onSelectFilter = viewModel::setToolFilter,
                                onSelectTool = viewModel::selectTool,
                                onOpenToolDetail = { tool ->
                                    navController.navigate(Routes.toolDetail(tool.id))
                                }
                            )
                        }

                        composable(
                            route = Routes.TOOL_DETAIL,
                            arguments = listOf(navArgument("toolId") { type = NavType.StringType })
                        ) { backStack ->
                            val toolId = backStack.arguments?.getString("toolId").orEmpty()
                            val tool = uiState.tools.firstOrNull { it.id == toolId }
                            ToolDetailScreen(
                                tool = tool,
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onToggleBookmark = { t ->
                                    viewModel.toggleBookmark("TOOL", t.id, t.name)
                                }
                            )
                        }

                        composable(Routes.CYBER_SECURITY) {
                            CyberSecurityScreen(
                                uiState = uiState,
                                onOpenMenu = { scope.launch { drawerState.open() } },
                                onOpenTopic = { topic ->
                                    navController.navigate(Routes.cyberTopic(topic.id))
                                }
                            )
                        }

                        composable(
                            route = Routes.CYBER_TOPIC,
                            arguments = listOf(navArgument("topicId") { type = NavType.StringType })
                        ) { backStack ->
                            val topicId = backStack.arguments?.getString("topicId").orEmpty()
                            val topic = uiState.cyberTopics.firstOrNull { it.id == topicId }
                            CyberTopicDetailScreen(
                                topic = topic,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.DOWNLOADS) {
                            DownloadsScreen(
                                uiState = uiState,
                                onOpenMenu = { scope.launch { drawerState.open() } },
                                onSelectFilter = viewModel::setDownloadFilter,
                                onStartDownload = viewModel::startDownload,
                                onCancelDownload = viewModel::cancelDownload,
                                onRetryDownload = viewModel::retryDownload,
                                onDeleteDownload = viewModel::deleteDownload,
                                onClearAllDownloads = viewModel::clearAllDownloads,
                                onBuildOpenIntent = viewModel::buildOpenIntent,
                                onBuildShareIntent = viewModel::buildShareIntent,
                                onReadPreviewText = viewModel::readDownloadPreview,
                                downloadsFolderPath = viewModel.getDownloadsFolderPath(),
                                onShowMessage = viewModel::showStatus
                            )
                        }

                        composable(Routes.COMMUNITY) {
                            CommunityScreen(
                                uiState = uiState,
                                onOpenMenu = { scope.launch { drawerState.open() } },
                                onOpenAdminConfig = { navController.navigate(Routes.ADMIN_PANEL) },
                                onTrackCommunityClick = viewModel::trackCommunityClick,
                                onShowMessage = viewModel::showStatus
                            )
                        }

                        composable(Routes.ABOUT) {
                            AboutScreen(
                                uiState = uiState,
                                onOpenMenu = { scope.launch { drawerState.open() } },
                                onToggleTheme = viewModel::cycleTheme,
                                onOpenCyberSecurity = { navigateTopLevel(Routes.CYBER_SECURITY) },
                                onShowMessage = viewModel::showStatus
                            )
                        }

                        composable(Routes.SEARCH) {
                            SearchScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onQueryChange = viewModel::onSearchQueryChanged,
                                onClearQuery = viewModel::clearSearch,
                                onOpenTutorial = { tut ->
                                    viewModel.trackTutorialOpened(tut)
                                    navController.navigate(Routes.tutorialDetail(tut.id))
                                },
                                onOpenTool = { tool ->
                                    viewModel.selectTool(tool)
                                    navController.navigate(Routes.toolDetail(tool.id))
                                },
                                onOpenTopic = { topic ->
                                    navController.navigate(Routes.cyberTopic(topic.id))
                                },
                                onOpenDownloads = { navigateTopLevel(Routes.DOWNLOADS) }
                            )
                        }

                        composable(Routes.SETTINGS) {
                            SettingsScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onSelectTheme = viewModel::setThemeMode,
                                onSetNotifications = viewModel::setNotificationsEnabled,
                                onSetAnalytics = viewModel::setAnalyticsEnabled,
                                onSetTtsRate = viewModel::setTtsSpeechRate,
                                onClearLearningHistory = viewModel::clearLearningHistory,
                                onOpenAdminPanel = { navController.navigate(Routes.ADMIN_PANEL) },
                                onShowMessage = viewModel::showStatus
                            )
                        }

                        composable(Routes.HELP) {
                            HelpScreen(onBack = { navController.popBackStack() })
                        }

                        composable(Routes.ADMIN_PANEL) {
                            AdminPanelScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onVerifyPin = viewModel::verifyAdminPin,
                                onLockAdmin = viewModel::lockAdminPanel,
                                onSaveTutorial = viewModel::saveTutorial,
                                onDeleteTutorial = viewModel::deleteTutorial,
                                onSaveLesson = viewModel::saveLesson,
                                onSaveTool = viewModel::saveTool,
                                onDeleteTool = viewModel::deleteTool,
                                onSaveResource = viewModel::saveCatalogResource,
                                onDeleteResource = viewModel::deleteCatalogResource,
                                onSaveSiteConfig = viewModel::saveSiteConfig,
                                onClearAnalytics = viewModel::clearAnalytics,
                                onResetCatalog = viewModel::resetCatalogToDefaults,
                                onExportCatalogJson = viewModel::exportCatalogJson,
                                onSyncRemoteCatalog = viewModel::syncRemoteCatalog
                            )
                        }
                    }

                    if (showBottomBar) {
                        DarkTerminalBottomBar(
                            currentRoute = currentRoute,
                            onNavigateTab = { tab ->
                                when (tab) {
                                    BottomNavTab.HOME -> navigateTopLevel(Routes.HOME)
                                    BottomNavTab.TUTORIALS -> navigateTopLevel(Routes.TUTORIALS)
                                    BottomNavTab.TOOLS -> navigateTopLevel(Routes.TOOLS)
                                    BottomNavTab.DOWNLOADS -> navigateTopLevel(Routes.DOWNLOADS)
                                    BottomNavTab.ABOUT -> navigateTopLevel(Routes.ABOUT)
                                }
                            },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = if (showBottomBar) 88.dp else 16.dp)
                            .navigationBarsPadding()
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String? = null,
    onClick: () -> Unit
) {
    val p = LocalDarkTerminalPalette.current
    NavigationDrawerItem(
        label = { Text(label) },
        selected = selected,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = null) },
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = p.neonPrimary.copy(alpha = 0.16f),
            selectedIconColor = p.neonPrimary,
            selectedTextColor = p.neonPrimary,
            unselectedIconColor = p.textSecondary,
            unselectedTextColor = p.textPrimary
        ),
        modifier = Modifier
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    )
}
