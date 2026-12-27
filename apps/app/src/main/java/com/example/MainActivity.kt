package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.firebase.FirebaseAuthManager
import com.example.firebase.FirestoreManager
import com.example.firebase.UserProfile
import com.example.ui.TestLocationScreen
import com.example.ui.components.AppBottomNav
import com.example.ui.components.AppDrawer
import com.example.ui.components.AuthScreen
import com.example.ui.components.OnboardingScreen
import com.example.ui.theme.Neutral950
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.FinSightViewModel
import com.example.ui.viewmodel.Screen
import com.example.v3.AIChatScreenV3
import com.example.v3.AIHubScreenV3
import com.example.v3.AnalyticsScreenV3
import com.example.v3.BudgetPlannerScreenV3
import com.example.v3.DashboardScreenV3
import com.example.v3.GoalsScreenV3
import com.example.v3.NotificationsScreenV3
import com.example.v3.ProfileScreenV3
import com.example.v3.ReportsScreenV3
import com.example.v3.TransactionsScreenV3
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: FinSightViewModel by viewModels()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            var loggedIn by remember { mutableStateOf(auth.currentUser != null) }
            var showOnboarding by remember { mutableStateOf(false) }
            val firestoreManager = remember { FirestoreManager() }

            LaunchedEffect(loggedIn) {
                if (loggedIn) {
                    auth.currentUser?.uid?.let { uid ->
                        if (firestoreManager.hasCompletedOnboarding(uid)) {
                            showOnboarding = false
                        } else {
                            showOnboarding = true
                        }
                    }
                }
            }

            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Neutral950) {
                    val scope = rememberCoroutineScope()
                    if (loggedIn) {
                        if (showOnboarding) {
                            OnboardingScreen { survey ->
                                auth.currentUser?.uid?.let { uid ->
                                    val profile = UserProfile(
                                        pocketMoney = survey.pocketMoney,
                                        dailySpending = survey.dailySpending,
                                        eatOutside = survey.eatOutside,
                                        entertainment = survey.entertainment,
                                        transport = survey.transport,
                                        savingRate = survey.savingRate
                                    )
                                    scope.launch {
                                        firestoreManager.saveUserProfile(uid, profile)
                                        showOnboarding = false
                                    }
                                }
                            }
                        } else {
                            AppMainContent(
                                viewModel = viewModel,
                                onLogout = {
                                    auth.signOut()
                                    loggedIn = false
                                    showOnboarding = false
                                }
                            )
                        }
                    } else {
                        AuthScreen(authManager = FirebaseAuthManager()) {
                            viewModel.refreshUserProfile()
                            loggedIn = true
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppMainContent(viewModel: FinSightViewModel, onLogout: () -> Unit) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val userEmail by viewModel.userEmail.collectAsState()
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    ModalNavigationDrawer(
        drawerState   = drawerState,
        drawerContent = {
            // ── M2: Premium AppDrawer replaces inline ModalDrawerSheet ────
            AppDrawer(
                userName      = userName,
                userEmail     = userEmail,
                currentScreen = currentScreen,
                onNavigate    = { screen ->
                    viewModel.currentScreen.value = screen
                    scope.launch { drawerState.close() }
                },
                onLogout      = {
                    onLogout()
                    scope.launch { drawerState.close() }
                }
            )
        }
    ) {
        Scaffold(
            // ── M2: Bottom nav hidden on full-screen AIChat ───────────────
            bottomBar = {
                if (currentScreen != Screen.AIChat) {
                    AppBottomNav(
                        currentScreen = currentScreen,
                        onTabSelected = { viewModel.currentScreen.value = it }
                    )
                }
            },
            containerColor = Neutral950
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(Neutral950)
            ) {
                AnimatedContent(
                    targetState  = currentScreen,
                    transitionSpec = {
                        fadeIn(tween(300)) togetherWith fadeOut(tween(200))
                    },
                    label = "ScreenTransition"
                ) { screen ->
                    when (screen) {
                        Screen.Dashboard -> DashboardScreenV3(
                            viewModel            = viewModel,
                            onAddExpense         = { viewModel.currentScreen.value = Screen.Transactions },
                            onAddIncome          = { viewModel.currentScreen.value = Screen.Transactions },
                            onAnalytics          = { viewModel.currentScreen.value = Screen.Analytics },
                            onAICoach            = { viewModel.currentScreen.value = Screen.AIHub },
                            onMenuClick          = { scope.launch { drawerState.open() } },
                            onNotificationsClick = { viewModel.currentScreen.value = Screen.Notifications }
                        )
                        Screen.Transactions  -> TransactionsScreenV3(viewModel)
                        Screen.Analytics     -> AnalyticsScreenV3(viewModel)
                        Screen.AIHub         -> AIHubScreenV3(viewModel, onChatClick = { viewModel.currentScreen.value = Screen.AIChat })
                        Screen.Profile       -> ProfileScreenV3(viewModel, onLogout = onLogout)
                        Screen.Notifications -> NotificationsScreenV3(viewModel)
                        Screen.Settings      -> ProfileScreenV3(viewModel, onLogout = onLogout)
                        Screen.BudgetPlanner -> BudgetPlannerScreenV3(viewModel)
                        Screen.Goals         -> GoalsScreenV3(viewModel)
                        Screen.Reports       -> ReportsScreenV3(viewModel)
                        Screen.AIChat        -> AIChatScreenV3(viewModel, onBack = { viewModel.currentScreen.value = Screen.AIHub })
                        Screen.Help          -> Box(
                            modifier          = Modifier.fillMaxSize(),
                            contentAlignment  = androidx.compose.ui.Alignment.Center
                        ) { androidx.compose.material3.Text("Support Center") }
                        Screen.TestLocation  -> TestLocationScreen()
                    }
                }
            }
        }
    }
}

// Navigation item specs are now internal to AppBottomNav.kt and AppDrawer.kt.
// These type aliases are kept for backward compatibility with any future references.
private data class NavigationItemSpec(val title: String, val screen: Screen, val activeIcon: ImageVector, val inactiveIcon: ImageVector)
