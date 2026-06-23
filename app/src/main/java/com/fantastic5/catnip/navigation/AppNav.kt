package com.fantastic5.catnip.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.fantastic5.catnip.prefs.ThemePreferences
import com.fantastic5.catnip.remote.firestore.FirebaseAuthRepository
import com.fantastic5.catnip.remote.firestore.FirebaseCategoryRepository
import com.fantastic5.catnip.remote.firestore.FirebaseExpenseRepository
import com.fantastic5.catnip.remote.firestore.FirebaseGoalRepository
import com.fantastic5.catnip.remote.firestore.FirebaseOwnedOutfitRepository
import com.fantastic5.catnip.remote.firestore.FirebaseQuestProgressService
import com.fantastic5.catnip.remote.firestore.FirebaseQuestRepository
import com.fantastic5.catnip.remote.firestore.FirebaseWalletRepository
import com.fantastic5.catnip.remote.supabase.SupabaseImageRepository
import com.fantastic5.catnip.ui.screens.AddEntryScreen
import com.fantastic5.catnip.ui.screens.BudgetScreen
import com.fantastic5.catnip.ui.screens.CategoriesScreen
import com.fantastic5.catnip.ui.screens.DressUpScreen
import com.fantastic5.catnip.ui.screens.EntriesScreen
import com.fantastic5.catnip.ui.screens.GraphScreen
import com.fantastic5.catnip.ui.screens.HomeScreen
import com.fantastic5.catnip.ui.screens.LoginScreen
import com.fantastic5.catnip.ui.screens.ProfileScreen
import com.fantastic5.catnip.ui.screens.QuestScreen
import com.fantastic5.catnip.ui.screens.SettingsScreen
import com.fantastic5.catnip.ui.screens.SignUpScreen
import com.fantastic5.catnip.ui.viewModel.AddCategoryViewModel
import com.fantastic5.catnip.ui.viewModel.AddCategoryViewModelFactory
import com.fantastic5.catnip.ui.viewModel.AddEntryViewModel
import com.fantastic5.catnip.ui.viewModel.AddEntryViewModelFactory
import com.fantastic5.catnip.ui.viewModel.AnalysisViewModel
import com.fantastic5.catnip.ui.viewModel.AnalysisViewModelFactory
import com.fantastic5.catnip.ui.viewModel.AuthViewModel
import com.fantastic5.catnip.ui.viewModel.AuthViewModelFactory
import com.fantastic5.catnip.ui.viewModel.BudgetViewModel
import com.fantastic5.catnip.ui.viewModel.BudgetViewModelFactory
import com.fantastic5.catnip.ui.viewModel.OwnedOutfitViewModelFactory
import com.fantastic5.catnip.ui.viewModel.CategoryViewModel
import com.fantastic5.catnip.ui.viewModel.CategoryViewModelFactory
import com.fantastic5.catnip.ui.viewModel.EntriesViewModel
import com.fantastic5.catnip.ui.viewModel.EntriesViewModelFactory
import com.fantastic5.catnip.ui.viewModel.OwnedOutfitViewModel
import com.fantastic5.catnip.ui.viewModel.ProfileViewModel
import com.fantastic5.catnip.ui.viewModel.ProfileViewModelFactory
import com.fantastic5.catnip.ui.viewModel.QuestViewModel
import com.fantastic5.catnip.ui.viewModel.QuestViewModelFactory
import com.fantastic5.catnip.ui.viewModel.SettingsViewModel
import com.fantastic5.catnip.ui.viewModel.WalletViewModel
import com.fantastic5.catnip.ui.viewModel.WalletViewModelFactory

private val drawerAnimatedRoutes = setOf(
    Routes.PROFILE,
    Routes.SETTINGS,
    Routes.QUESTS,
    Routes.DRESSUP
)

@Composable
fun AppNav(
    onExit: () -> Unit,
    navController: NavHostController = rememberNavController()
) {

    val context = LocalContext.current

    val settingsVm: SettingsViewModel = viewModel(
        factory = SettingsViewModel.factory(ThemePreferences(context))
    )

    //Title: Android: Correct way to initialize ViewModel with dependencies, ViewModelProviderFactory
    //Author: Josip Domazet
    //Date: 9 May 2023
    //Version: [14 May 2023]
    //Available: <https://stackoverflow.com/questions/76210060/android-correct-way-to-initialize-viewmodel-with-dependencies-viewmodelprovide>


//    val db = CatnipDatabase.getDatabase(context)

    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(FirebaseAuthRepository())
    )

    val session by authViewModel.sessionState.collectAsState()

    val walletRepository = remember {
        FirebaseWalletRepository()
    }

    val questRepository = remember {
        FirebaseQuestRepository(
            walletRepository = walletRepository
        )
    }

    val walletVm: WalletViewModel = viewModel(
        factory = WalletViewModelFactory(
            repository = walletRepository
        )
    )

    LaunchedEffect(session.userId) {
        walletVm.setUserId(session.userId)
    }

    val catnip by walletVm.catnipBalance.collectAsStateWithLifecycle()

    val questProgressService = remember {
        FirebaseQuestProgressService()
    }
    val expenseRepository = remember {
        FirebaseExpenseRepository()
    }
    val imageRepository = remember {
        SupabaseImageRepository(context)
    }
    val categoryRepository = remember {
        FirebaseCategoryRepository()
    }

    val entriesVm: EntriesViewModel = viewModel(
        factory = EntriesViewModelFactory(
            repository = expenseRepository,
            imageRepository = imageRepository,
            categoryRepository = categoryRepository
        )
    )



    val categoryVm: CategoryViewModel = viewModel(
        factory = CategoryViewModelFactory(categoryRepository)
    )

    val addCategoryVm: AddCategoryViewModel = viewModel(
        factory = AddCategoryViewModelFactory(
            repository = categoryRepository,
            questProgressService = questProgressService
        )
    )

    val addEntryVm: AddEntryViewModel = viewModel(
        factory = AddEntryViewModelFactory(
            expenseRepository = expenseRepository,
            categoryRepository = categoryRepository,
            imageRepository = imageRepository,
            questProgressService = questProgressService
        )
    )

    val firebaseGoalRepository = remember {
        FirebaseGoalRepository(
            categoryRepository = categoryRepository
        )
    }

    val goalsVm: BudgetViewModel = viewModel(
        factory = BudgetViewModelFactory(
            repository = firebaseGoalRepository,
            questProgressService = questProgressService
        )
    )

    val questVm: QuestViewModel = viewModel(
        factory = QuestViewModelFactory(
            repository = questRepository
        )
    )

    val profileVm: ProfileViewModel = viewModel(
        factory = ProfileViewModelFactory(
            expenseRepository = expenseRepository,
            questRepository = questRepository
        )
    )
    val analysisVm: AnalysisViewModel = viewModel(
        factory = AnalysisViewModelFactory(
            expenseRepository = expenseRepository,
            goalRepository = firebaseGoalRepository
        )
    )
//    val analysisVm: AnalysisViewModel = viewModel()

    val ownedOutfitRepository = FirebaseOwnedOutfitRepository()

    val ownedOutfitVm: OwnedOutfitViewModel = viewModel(
        factory = OwnedOutfitViewModelFactory(ownedOutfitRepository)
    )




    AppScaffold(
        navController = navController,
        onExit = onExit,
        username = session.username,
        onSignOut = {
            authViewModel.signOut()
            navController.navigate(Routes.LOGIN) {
                popUpTo(0)
            }
        },
        catnip = catnip
    ) { contentModifier ->

        NavHost(
            navController = navController,
            startDestination = Routes.LOGIN,
            modifier = contentModifier,
            enterTransition = {
                val initialRoute = initialState.destination.route
                val targetRoute = targetState.destination.route

                if (targetRoute in drawerAnimatedRoutes || initialRoute in drawerAnimatedRoutes) {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(300)
                    )
                } else {
                    EnterTransition.None
                }
            },

            //Title: Quick guide to Animations in Compose
            //Author: Android Developers
            //Date: 27 April 2026
            //Version: 1
            //Available: https://developer.android.com/develop/ui/compose/animation/quick-guide

            exitTransition = {
                val initialRoute = initialState.destination.route
                val targetRoute = targetState.destination.route

                if (targetRoute in drawerAnimatedRoutes || initialRoute in drawerAnimatedRoutes) {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(300)
                    )
                } else {
                    ExitTransition.None
                }
            },
            popEnterTransition = {
                val initialRoute = initialState.destination.route
                val targetRoute = targetState.destination.route

                if (targetRoute in drawerAnimatedRoutes || initialRoute in drawerAnimatedRoutes) {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(300)
                    )
                } else {
                    EnterTransition.None
                }
            },
            popExitTransition = {
                val initialRoute = initialState.destination.route
                val targetRoute = targetState.destination.route

                if (targetRoute in drawerAnimatedRoutes || initialRoute in drawerAnimatedRoutes) {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(300)
                    )
                } else {
                    ExitTransition.None
                }
            }
        ) {

            composable(Routes.LOGIN) {
                LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = { _ ->
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onNavigateToSignUp = {
                        navController.navigate(Routes.SIGN_UP)
                    }
                )
            }

            composable(Routes.SIGN_UP) {
                SignUpScreen(
                    viewModel = authViewModel,
                    onSignUpSuccess = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.navigate(Routes.LOGIN)
                    }
                )
            }

            composable(Routes.HOME) {
                HomeScreen(
                    userId = session.userId,
                    budgetVm = goalsVm,
                    entriesVm = entriesVm,
                    onOpenProfile = { navController.navigate(Routes.PROFILE) },
                    onOpenCategory = { navController.navigate(Routes.CATEGORIES) },
                    onOpenAnalysis = { navController.navigate(Routes.ANALYSIS) },
                    onOpenAddEntry = { navController.navigate(Routes.ADDENTRY) },
                    onOpenBudget = { navController.navigate(Routes.BUDGETS) },
                    onOpenExpenses = { navController.navigate(Routes.ENTRIES) }
                )
            }


            composable(Routes.SETTINGS) {
                SettingsScreen(
                    settingsVm = settingsVm,
                    onContinue = { navController.popBackStack() },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.PROFILE) {

                LaunchedEffect(session.userId) {
                    profileVm.setUserId(session.userId)
                }

                val profileStats by profileVm.stats.collectAsStateWithLifecycle()

                ProfileScreen(
                    username = session.username,
                    email = session.email,
                    joinedDate = session.joinedDate,
                    totalEntries = profileStats.totalEntries,
                    completedQuests = profileStats.completedQuests,
                    onLogout = {
                        authViewModel.signOut()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(0)
                        }
                    },
                    onContinue = {},
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.CATEGORIES) {
                CategoriesScreen(
                    categoryViewModel = categoryVm,
                    addCategoryViewModel = addCategoryVm,
                    userId = session.userId,
                    onBack = { navController.popBackStack() },
                    entriesViewModel = entriesVm
                )
            }


            composable(Routes.BUDGETS) {
                BudgetScreen(
                    budgetVm = goalsVm,
                    userId = session.userId,
                    onContinue = { navController.popBackStack() }
                )
            }

            composable(Routes.ENTRIES) {
                EntriesScreen(
                    userId = session.userId,
                    entriesVm = entriesVm,
                    onOpenAddEntry = { navController.navigate(Routes.ADDENTRY) },
                    onContinue = { navController.popBackStack() }
                )
            }

            composable(Routes.ADDENTRY) {
                AddEntryScreen(
                    userId = session.userId,
                    addEntryVm = addEntryVm,
                    onContinue = { navController.popBackStack() },
                    onBack = { navController.popBackStack() }

                )
            }

            composable(Routes.ANALYSIS) {
                GraphScreen(
                    analysisVm = analysisVm,
                    userId = session.userId,
                    onContinue = { navController.popBackStack() }
                )
            }

            composable(Routes.QUESTS) {
                QuestScreen(
                    userId = session.userId,
                    questVm = questVm,
                    onContinue = { navController.popBackStack() },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.DRESSUP) {
                DressUpScreen(
                    userId = session.userId,
                    walletViewModel = walletVm,
                    ownedOutfitViewModel = ownedOutfitVm,
                    onContinue = { navController.popBackStack() }
                )
            }
        }
    }
}
