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
                    onClickAdd = { navController.navigate(AddRoute) }
                )
            }

            composable<CollectionRoute> {
                KoleksiScreen()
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
                FavoritScreen()
            }

            composable<HistoryRoute> {
                RiwayatScreen(
                    onBookClick = { bookId -> // sesuaikan nama parameter callback di RiwayatScreen
                        navController.navigate(BookDetailRoute(bookId = bookId.toString()))
                    }
                )
            }

            composable<BookDetailRoute> {
                PenandaTerakhirScreen(
                    onBackClick = { navController.popBackStack() },
                    onContinueReadingClick = { navController.navigate(ReadBookRoute(bookId = "1"))}
                )
            }

            composable<ReadBookRoute> {
                ProgresScreen(
                    onBackClick = { navController.popBackStack() },
                    onPauseReadingClick = { navController.popBackStack()}
                )
            }
        }
    }
}