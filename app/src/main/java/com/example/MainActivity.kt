package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.i18n.Strings
import com.example.ui.i18n.UiText
import com.example.ui.i18n.isPersian
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PlanScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.theme.Harvest50Theme
import com.example.viewmodel.AppTab
import com.example.viewmodel.GardenViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: GardenViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            Harvest50Theme(language = state.settings.language) {
                Harvest50App(viewModel = viewModel)
            }
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val label: UiText,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val destinations = listOf(
    NavDestination(AppTab.HOME, Strings.navHome, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavDestination(AppTab.PLAN, Strings.navPlan, Icons.Rounded.GridView, Icons.Outlined.GridView, "nav_plan"),
    NavDestination(AppTab.GUIDE, Strings.navGuide, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "nav_guide"),
    NavDestination(AppTab.TASKS, Strings.navTasks, Icons.Rounded.CheckCircle, Icons.Outlined.CheckCircle, "nav_tasks"),
    NavDestination(AppTab.TOOLS, Strings.navTools, Icons.Rounded.Build, Icons.Outlined.Build, "nav_tools")
)

@Composable
fun Harvest50App(
    viewModel: GardenViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val guideIndex by viewModel.guideCropIndex.collectAsStateWithLifecycle()
    val tasksSubTab by viewModel.tasksSubTab.collectAsStateWithLifecycle()
    val toolsSubTab by viewModel.toolsSubTab.collectAsStateWithLifecycle()
    val isFa = state.settings.language.isPersian()

    if (currentTab != AppTab.HOME) {
        BackHandler {
            viewModel.selectTab(AppTab.HOME)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                NavigationRail(
                    modifier = Modifier.fillMaxHeight(),
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    destinations.forEach { dest ->
                        val selected = currentTab == dest.tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(dest.tab) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label.get(isFa)
                                )
                            },
                            label = { Text(dest.label.get(isFa)) },
                            modifier = Modifier.testTag(dest.testTag)
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f)) {
                    ScreenHost(state, currentTab, guideIndex, tasksSubTab, toolsSubTab, viewModel)
                }
            }
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label.get(isFa)
                                    )
                                },
                                label = { Text(dest.label.get(isFa)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    ScreenHost(state, currentTab, guideIndex, tasksSubTab, toolsSubTab, viewModel)
                }
            }
        }
    }
}

@Composable
private fun ScreenHost(
    state: com.example.viewmodel.GardenUiState,
    currentTab: AppTab,
    guideIndex: Int,
    tasksSubTab: Int,
    toolsSubTab: Int,
    viewModel: GardenViewModel
) {
    if (state.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    when (currentTab) {
        AppTab.HOME -> HomeScreen(
            state = state,
            onSelectClimateZone = viewModel::setClimateZone,
            onSetFamilySize = viewModel::setFamilySize,
            onToggleLanguage = viewModel::toggleLanguage,
            onToggleDroughtMode = viewModel::toggleDroughtMode,
            onBuildShareText = viewModel::buildShareSummaryText,
            onOpenPlan = { viewModel.selectTab(AppTab.PLAN) },
            onOpenCropGuide = viewModel::openGuideForCrop,
            onOpenBuildGuide = {
                viewModel.selectGuideIndex(5)
                viewModel.selectTab(AppTab.GUIDE)
            },
            onOpenPantry = {
                viewModel.selectTasksSubTab(1)
                viewModel.selectTab(AppTab.TASKS)
            },
            onOpenTasks = {
                viewModel.selectTasksSubTab(0)
                viewModel.selectTab(AppTab.TASKS)
            },
            onOpenTools = viewModel::openToolsTab
        )

        AppTab.PLAN -> PlanScreen(
            state = state,
            onSaveStack = viewModel::saveStackUpdate,
            onSetAreaSqm = viewModel::setCourtyardArea,
            onSetMaxTiers = viewModel::setDefaultMaxTiers,
            onAutoOptimize = viewModel::autoOptimizeLayout
        )

        AppTab.GUIDE -> GuideScreen(
            selectedIndex = guideIndex,
            onSelectIndex = viewModel::selectGuideIndex,
            activeZone = state.settings.climateZone,
            buildChecklist = state.buildChecklist,
            completedGuideSteps = state.settings.completedGuideSteps,
            onToggleGuideStep = viewModel::toggleGuideStep,
            onToggleBuildItem = viewModel::toggleBuildChecklistItem
        )

        AppTab.TASKS -> TasksScreen(
            state = state,
            subTabIndex = tasksSubTab,
            onSelectSubTab = viewModel::selectTasksSubTab,
            onToggleTask = viewModel::toggleTask,
            onAddTask = viewModel::addCustomTask,
            onDeleteTask = viewModel::deleteTask,
            onResetTasks = viewModel::resetDailyTasks,
            onAddHarvest = viewModel::addHarvest,
            onDeleteHarvest = viewModel::deleteHarvest,
            onAddWaterLog = viewModel::addWaterLog,
            onAddPantryItem = viewModel::addPantryItem,
            onAdjustPantryQty = viewModel::adjustPantryQty,
            onDeletePantryItem = viewModel::deletePantryItem,
            onSetReminders = viewModel::setReminders,
            onTestReminder = viewModel::testReminderNow,
            onExportJson = viewModel::exportBackupJson,
            onImportJson = viewModel::importBackupJson,
            onBuildShareText = viewModel::buildShareSummaryText
        )

        AppTab.TOOLS -> ToolsScreen(
            state = state,
            subTabIndex = toolsSubTab,
            onSelectSubTab = viewModel::selectToolsSubTab
        )
    }
}
