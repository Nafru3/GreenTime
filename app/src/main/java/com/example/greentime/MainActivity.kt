package com.example.greentime

import android.os.Bundle
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.greentime.ui.theme.GreenTimeTheme
import com.example.greentime.views.challenges.ChallengeScreen
import com.example.greentime.views.home.HomeScreen
import com.example.greentime.views.home.AppDetailsScreen
import com.example.greentime.views.limit.LimitScreen
import com.example.greentime.views.permission.PermissionView
import com.example.greentime.views.permission.PermissionViewModel
import com.example.greentime.views.social.SocialView
import com.example.greentime.views.social.SocialLoginView
import com.example.greentime.views.session.SessionViewModel
import com.example.greentime.views.stats.StatScreen
import com.example.greentime.views.stats.StatsScreen
import com.example.greentime.views.welcome.WelcomeScreen
import com.example.test.BarChartFilled
import com.example.test.BarChartOutlined
import com.example.test.GroupFilled
import com.example.test.GroupOutlined
import com.example.test.HomeFilled
import com.example.test.HomeOutlined
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            GreenTimeTheme {
                GreenTimeApp()
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun GreetingPreview() {
    GreenTimeTheme {
        GreenTimeApp()
    }
}

enum class Destinations(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val contentDescription: String
) {
    Home(
        route = "home",
        label = "Accueil",
        icon = HomeOutlined,
        selectedIcon = HomeFilled,
        contentDescription = "Accueil"
    ),
    Stats(
        route = "stats",
        label = "Stats",
        icon = BarChartOutlined,
        selectedIcon = BarChartFilled,
        contentDescription = "Statistiques"
    ),
    Challenges(
        route = "challenges",
        label = "Défis",
        icon = Icons.Filled.LocalFireDepartment,
        selectedIcon = Icons.Filled.LocalFireDepartment,
        contentDescription = "Défis et série"
    ),
    Social(
        route = "social",
        label = "Social",
        icon = GroupOutlined,
        selectedIcon = GroupFilled,
        contentDescription = "Social"
    )
}

@Composable
fun GreenTimeApp() {
    val context = LocalContext.current
    val permissionViewModel = remember { PermissionViewModel() }
    val sessionViewModel: SessionViewModel = hiltViewModel()
    val authenticationState by sessionViewModel.isAuthenticated.collectAsState()
    // État mémorisé pour savoir si l'accès aux stats d'utilisation est autorisé
    var isAuthorized by remember { mutableStateOf(permissionViewModel.hasUsagePermission(context)) }

    val lifecycleOwner = LocalLifecycleOwner.current
    
    // Observer le cycle de vie pour revérifier la permission en temps réel 
    // (ex: lorsque l'utilisateur revient des paramètres système après avoir activé l'accès)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                // Dès que l'application redevient active, on met à jour l'état de la permission
                isAuthorized = permissionViewModel.hasUsagePermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            // Nettoyage de l'observateur lorsque le composable est détruit
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Si la permission n'est pas accordée, on affiche UNIQUEMENT l'écran de permission (sans Scaffold ni Navbar)
    if (!isAuthorized) {
        PermissionView()
        return
    }

    val isAuthenticated = authenticationState ?: false
    if (authenticationState == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val navController = rememberNavController()
    val startDestination = if (isAuthenticated) Destinations.Home.route else "welcome"

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val availableDestinations = Destinations.entries
    val showBottomBar = availableDestinations.any { it.route == currentRoute }

    Scaffold(
        modifier = Modifier,
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    windowInsets = NavigationBarDefaults.windowInsets,
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onBackground
                ) {
                    availableDestinations.forEach { destination ->
                        val selected = currentRoute == destination.route

                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                val route = if (
                                    destination == Destinations.Social && !isAuthenticated
                                ) {
                                    "login"
                                } else {
                                    destination.route
                                }
                                navController.navigate(route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) destination.selectedIcon else destination.icon,
                                    contentDescription = destination.contentDescription
                                )
                            },
                            label = { Text(destination.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { contentPadding ->
        AppNavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(contentPadding),
            sessionViewModel = sessionViewModel,
            isAuthenticated = isAuthenticated
        )
    }
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier,
    sessionViewModel: SessionViewModel,
    isAuthenticated: Boolean
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable("welcome") {
            WelcomeScreen(
                onLoginClick = { navController.navigate("login") },
                onContinueClick = {
                    navController.navigate(Destinations.Home.route) {
                        popUpTo("welcome") { inclusive = true }
                    }
                }
            )
        }
        composable("login") {
            SocialLoginView(
                onBackClick = { navController.popBackStack() },
                onAccountStatusChanged = { authenticated ->
                    sessionViewModel.setAuthenticated(authenticated)
                    if (authenticated) {
                        navController.navigate(Destinations.Home.route) {
                            popUpTo("login") { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }
        composable(Destinations.Home.route) {
            HomeScreen(
                onNavigateToLimit = { navController.navigate("limit") },
                onAppClick = { packageName ->
                    navController.navigate("app-details/${Uri.encode(packageName)}")
                }
            )
        }
        composable(
            route = "app-details/{packageName}",
            arguments = listOf(navArgument("packageName") { type = NavType.StringType })
        ) { backStackEntry ->
            AppDetailsScreen(
                packageName = Uri.decode(backStackEntry.arguments?.getString("packageName").orEmpty()),
                onBackClick = { navController.popBackStack() },
                onAddLimit = { navController.navigate("limit") }
            )
        }
        composable(Destinations.Stats.route) {
            StatScreen(
                onAppClick = { packageName ->
                    navController.navigate("app-details/${Uri.encode(packageName)}")
                }
            )
        }
        composable(Destinations.Challenges.route) {
            ChallengeScreen(onContinue = {
                navController.navigate(Destinations.Home.route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            })
        }
        composable(Destinations.Social.route) {
            if (isAuthenticated) {
                SocialView(
                    onAccountStatusChanged = { authenticated ->
                        sessionViewModel.setAuthenticated(authenticated)
                        if (!authenticated) {
                            navController.navigate(Destinations.Home.route) {
                                popUpTo(Destinations.Social.route) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                )
            } else {
                LaunchedEffect(Unit) {
                    navController.navigate("login") {
                        popUpTo(Destinations.Social.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
        }
        composable("limit") { 
            LimitScreen(onBackClick = { navController.popBackStack() })
        }
    }
}
