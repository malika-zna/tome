package id.ac.ub.tome.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import id.ac.ub.tome.fitur_buka_riwayat.ui.PenandaTerakhirScreen
import id.ac.ub.tome.fitur_buka_riwayat.ui.RiwayatScreen
import id.ac.ub.tome.fitur_favorit_bulanan.ui.FavoritScreen
import id.ac.ub.tome.fitur_favorit_bulanan.ui.HomeScreen
import id.ac.ub.tome.fitur_favorit_bulanan.ui.KoleksiScreen
import id.ac.ub.tome.fitur_progres_halaman.ui.ProgresScreen
import id.ac.ub.tome.fitur_tambah.ui.TambahScreen
import id.ac.ub.tome.shared_ui.BottomNav
import id.ac.ub.tome.shared_ui.BottomNavItem
import id.ac.ub.tome.ui.theme.BgCream

@Composable
fun TomeNavGraph() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val navItems = listOf(
        BottomNavItem(HomeRoute, "Beranda", Icons.Outlined.Home),
        BottomNavItem(CollectionRoute, "Koleksi", Icons.Outlined.CollectionsBookmark),
        BottomNavItem(FavoriteRoute, "Favorit", Icons.Outlined.FavoriteBorder),
        BottomNavItem(HistoryRoute, "Riwayat", Icons.Outlined.Schedule)
    )

    val currentRoute: Any? = navItems.firstOrNull { item ->
        currentDestination?.hierarchy?.any { it.hasRoute(item.route::class) } == true
    }?.route

    Scaffold(
        modifier = Modifier.fillMaxSize().background(BgCream),
        bottomBar = {
            if (currentRoute != null) {
                Surface(
                    color = BgCream,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BottomNav(
                        items = navItems,
                        currentRoute = currentRoute,
                        onNavigate = { targetRoute ->
                            navController.navigate(targetRoute) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<HomeRoute> {
                HomeScreen(
                    onClickAdd = { navController.navigate(AddRoute) },
                    onBookClick = { bookId -> navController.navigate(BookDetailRoute(bookId = bookId.toString())) }
                )
            }

            composable<CollectionRoute> {
                KoleksiScreen(
                    onClickAdd = { navController.navigate(AddRoute) },
                    onBookClick = { bookId -> navController.navigate(BookDetailRoute(bookId = bookId.toString())) }
                )
            }

            composable<AddRoute> {
                TambahScreen(
                    onBackClick = { navController.popBackStack() },
                    onAddToCollection = {
                        navController.navigate(HomeRoute) {
                            popUpTo<AddRoute> { inclusive = true }
                        }
                    }
                )
            }

            composable<FavoriteRoute> {
                FavoritScreen(
                    onBookClick = { bookId -> navController.navigate(BookDetailRoute(bookId = bookId.toString())) }
                )
            }

            composable<HistoryRoute> {
                RiwayatScreen(
                    onLogClick = { readingLog ->
                        navController.navigate(BookDetailRoute(bookId = readingLog.bookId.toString()))
                    }
                )
            }

            composable<BookDetailRoute> {backStackEntry ->
                val route: BookDetailRoute = backStackEntry.toRoute()
                val bookId = route.bookId.toIntOrNull() ?: 0

                PenandaTerakhirScreen(
                    bookId = bookId,
                    onBackClick = { navController.popBackStack() },
                    onContinueReadingClick = { statusBadge ->
                        navController.navigate(ReadBookRoute(bookId = route.bookId, statusBadge = statusBadge))
                    }
                )
            }

            composable<ReadBookRoute> {backStackEntry ->
                val route: ReadBookRoute = backStackEntry.toRoute()
                val bookId = route.bookId.toIntOrNull() ?: 0
                val statusBadge = route.statusBadge

                ProgresScreen(
                    bookId = bookId,
                    statusBadge = statusBadge,
                    onBackClick = { navController.popBackStack() },
                    onPauseReadingClick = { navController.popBackStack() }
                )
            }
        }
    }
}