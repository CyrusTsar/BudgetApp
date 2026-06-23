package com.fantastic5.catnip.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.fantastic5.catnip.R
import com.fantastic5.catnip.ui.components.CatnipBalanceBadge
import com.fantastic5.catnip.ui.theme.BottomBarDark
import com.fantastic5.catnip.ui.theme.FontColor
import com.fantastic5.catnip.ui.theme.TopBarPurple
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    navController: NavHostController,
    onExit: () -> Unit,
    username: String,
    onSignOut: () -> Unit,
    catnip: Int = 0,
    content: @Composable (Modifier) -> Unit,
) {

    // =========================
    // DRAWER + NAV STATE
    // =========================

    // Controls open/close state of side navigation drawer
    val drawerState = rememberDrawerState(DrawerValue.Closed)

    // Coroutine scope used to open/close drawer
    val scope = rememberCoroutineScope()

    // Observe current navigation route
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val hideCatnipRoutes = setOf(
        Routes.PROFILE,
        Routes.SETTINGS,
        Routes.LOGIN,
        Routes.SIGN_UP
    )

    val showCatnip = currentRoute !in hideCatnipRoutes

    // =========================
    // NAVIGATION VISIBILITY LOGIC
    // =========================

    val hiddenNavRoutes = setOf(
        Routes.LOGIN,
        Routes.SIGN_UP,
        Routes.ADDENTRY,
        Routes.ADDCATEGORY
    )



    // Show navigation everywhere except login/signup
    val showNav = currentRoute !in hiddenNavRoutes

    // Determines if back button should be shown
    val canGoBack = navController.previousBackStackEntry != null

    // =========================
    // DYNAMIC SCREEN TITLE
    // =========================

    val title = when (currentRoute) {
        Routes.SETTINGS -> "Settings"
        Routes.HOME -> "Home"
        Routes.PROFILE -> "Profile"
        Routes.CATEGORIES -> "Category"
        Routes.ADDCATEGORY -> "Add Category"
        Routes.ENTRIES -> "Entries"
        Routes.ADDENTRY -> "Add Entry"
        Routes.ANALYSIS -> "Analysis"
        Routes.QUESTS -> "Catnip Quest"
        Routes.DRESSUP -> "Cat Dress Up"
        Routes.BUDGETS -> "Budgets"
        Routes.SIGN_UP -> "Sign Up"
        Routes.LOGIN -> "Login"
        else -> "Home"
    }

    // =========================
    // BOTTOM NAV ITEMS
    // =========================

    val bottomItems = remember {
        listOf(
            BottomNavItem(Routes.ENTRIES, "Entries", R.drawable.recordicon),
            BottomNavItem(Routes.CATEGORIES, "Categories", R.drawable.categoryicon),
            BottomNavItem(Routes.HOME, "Home", R.drawable.home1),
            BottomNavItem(Routes.DRESSUP, "DressUp", R.drawable.dressicon),
            BottomNavItem(Routes.BUDGETS, "Budgets", R.drawable.goalsicon)
        )
    }

    // =========================
    // SIDE NAVIGATION DRAWER
    // =========================

    ModalNavigationDrawer(
        drawerState = drawerState,

        // Disable gestures on login/signup screens
        gesturesEnabled = showNav,

        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.primary
            ) {

                Spacer(Modifier.height(12.dp))

                // =========================
                // PROFILE HEADER
                // =========================

                NavigationDrawerItem(
                    label = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = MaterialTheme.colorScheme.secondary,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Profile picture
                            Image(
                                painter = painterResource(id = R.drawable.pfp),
                                contentDescription = "Profile",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = username,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = FontColor
                                )

                                Text(
                                    text = "View Profile",
                                    fontSize = 14.sp,
                                    color = FontColor.copy(alpha = 0.7f)
                                )

                            }
                        }
                    },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(Routes.PROFILE) { launchSingleTop = true }
                    }
                )

                Spacer(modifier = Modifier.height(15.dp))

                // =========================
                // SETTINGS
                // =========================

                NavigationDrawerItem(
                    label = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = Color(0xFFfff4ea),
                                    shape = RoundedCornerShape(9.dp)
                                )
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Image(
                                painter = painterResource(id = R.drawable.settings),
                                contentDescription = "SETTINGS",
                                modifier = Modifier.size(50.dp)
                            )

                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "SETTINGS",
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(Routes.SETTINGS) { launchSingleTop = true }
                    }
                )

                Spacer(modifier = Modifier.height(15.dp))


                // Source - https://stackoverflow.com/a/68789205
                // Posted by Phil Dukhov
                // Retrieved 2026-04-05, License - CC BY-SA 4.0

                // =========================
                // QUESTS
                // =========================

                NavigationDrawerItem(
                    label = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = Color(0xFFfff4ea),
                                    shape = RoundedCornerShape(9.dp)
                                )
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Image(
                                painter = painterResource(id = R.drawable.home),
                                contentDescription = "QUESTS",
                                modifier = Modifier.size(50.dp)
                            )

                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "QUESTS",
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(Routes.QUESTS) { launchSingleTop = true }
                    }
                )
                Spacer(modifier = Modifier.height(15.dp))

                // =========================
                // ANALYSIS
                // =========================

                NavigationDrawerItem(
                    label = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = Color(0xFFfff4ea),
                                    shape = RoundedCornerShape(9.dp)
                                )
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Image(
                                painter = painterResource(id = R.drawable.graphicon),
                                contentDescription = "ANALYSIS",
                                modifier = Modifier.size(50.dp)
                            )

                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ANALYSIS",
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(Routes.ANALYSIS) { launchSingleTop = true }
                    }
                )

                Spacer(modifier = Modifier.height(15.dp))

                // =========================
                // SIGN OUT
                // =========================

                NavigationDrawerItem(
                    label = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = Color(0xFFE48782),
                                    shape = RoundedCornerShape(9.dp)
                                )
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Image(
                                painter = painterResource(id = R.drawable.signouticon),
                                contentDescription = "SIGNOUT",
                                modifier = Modifier.size(50.dp)
                            )

                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "SIGN OUT",
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onSignOut()
                    }
                )
            }
        }
    ) {

        // =========================
        // MAIN SCAFFOLD
        // =========================

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,

            // =========================
            // TOP BAR
            // =========================

            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = TopBarPurple,
                        titleContentColor = FontColor,
                        navigationIconContentColor = FontColor
                    ),
                    title = {
//                        Text(text = title, fontWeight = FontWeight.Bold)
                    },
                    actions = {
                        if (showCatnip) {
                            CatnipBalanceBadge(catnip = catnip)

                            Spacer(modifier = Modifier.width(8.dp))
                        }
                    },
                    navigationIcon = {
                        if (showNav) {
                            // Menu button (opens drawer)
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } }
                            ) {
                                Icon(Icons.Filled.Menu, contentDescription = "Menu")
                            }
                        } else if (canGoBack) {
                            // Back button (for auth screens)
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                        }
                    }
                )
            },

            // =========================
            // BOTTOM NAVIGATION BAR
            // =========================

            bottomBar = {
                if (showNav) {
                    NavigationBar(containerColor = BottomBarDark) {

                        bottomItems.forEach { item ->

                            // Keep correct tab selected even on sub-screens
                            val selected = when (currentRoute) {
                                Routes.ADDENTRY -> item.route == Routes.ENTRIES
                                Routes.ADDCATEGORY -> item.route == Routes.CATEGORIES
                                else -> currentRoute == item.route
                            }

                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.startDestinationId) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = FontColor,
                                    selectedTextColor = FontColor,
                                    unselectedIconColor = FontColor.copy(alpha = 0.6f),
                                    unselectedTextColor = FontColor.copy(alpha = 0.6f),
                                    indicatorColor = Color.Transparent
                                ),
                                icon = {
                                    Icon(
                                        painter = painterResource(id = item.iconRes),
                                        contentDescription = item.label,
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                label = { Text(item.label) }
                            )
                        }
                    }
                }
            }
        ) { paddingValues ->
            // Inject padding into screen content
            content(Modifier.padding(paddingValues))
        }
    }
}