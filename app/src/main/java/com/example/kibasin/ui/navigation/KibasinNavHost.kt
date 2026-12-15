package com.example.kibasin.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.kibasin.ui.screen.DaftarScreen
import com.example.kibasin.ui.screen.DetailScreen
import com.example.kibasin.ui.screen.FormScreen
import com.example.kibasin.KibasinApp
import com.example.kibasin.ui.screen.HomeScreen
import com.example.kibasin.ui.screen.LoginScreen
import com.example.kibasin.ui.screen.PengaturanScreen
import com.example.kibasin.ui.screen.RiwayatScreen
import com.example.kibasin.ui.screen.SimulasiScreen
import com.example.kibasin.ui.screen.SplashScreen
import com.example.kibasin.ui.screen.StatistikScreen
import com.example.kibasin.ui.theme.kibas

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val HOME = "home"
    const val DAFTAR = "daftar"
    const val SIMULASI = "simulasi"
    const val STATISTIK = "statistik"
    const val RIWAYAT = "riwayat"
    const val DETAIL = "detail/{id}"
    const val FORM = "form/{id}"
    const val PENGATURAN = "pengaturan"

    fun detail(id: Long) = "detail/$id"
    fun form(id: Long = 0L) = "form/$id"
}

private data class TabItem(val route: String, val label: String, val ikon: ImageVector)

private val tabs = listOf(
    TabItem(Routes.HOME, "Beranda", Icons.Default.Home),
    TabItem(Routes.DAFTAR, "Matkul", Icons.AutoMirrored.Filled.MenuBook),
    TabItem(Routes.SIMULASI, "Simulasi", Icons.Default.Calculate),
    TabItem(Routes.STATISTIK, "Statistik", Icons.Default.BarChart),
    TabItem(Routes.RIWAYAT, "Semester", Icons.Default.School)
)

@Composable
fun KibasinNavHost() {
    val nav = rememberNavController()
    val entri by nav.currentBackStackEntryAsState()
    val rute = entri?.destination?.route
    val tampilBar = tabs.any { it.route == rute }

    // Gerbang login Firebase: aktif hanya kalau google-services.json terpasang.
    val auth = (LocalContext.current.applicationContext as KibasinApp).authRepository
    val pengguna by auth.pengguna.collectAsStateWithLifecycle(initialValue = auth.penggunaSaatIni())
    LaunchedEffect(pengguna, rute) {
        if (!auth.tersedia || rute == null || rute == Routes.SPLASH) return@LaunchedEffect
        if (pengguna == null && rute != Routes.LOGIN) {
            // Keluar akun: kosongkan back stack lalu ke layar masuk
            nav.navigate(Routes.LOGIN) { popUpTo(nav.graph.id) { inclusive = true } }
        } else if (pengguna != null && rute == Routes.LOGIN) {
            nav.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = { if (tampilBar) KibasinBottomBar(rute, nav) }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Routes.SPLASH,
            modifier = Modifier.padding(bottom = padding.calculateBottomPadding())
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(onSelesai = {
                    val tujuan = if (auth.tersedia && auth.penggunaSaatIni() == null) Routes.LOGIN else Routes.HOME
                    nav.navigate(tujuan) { popUpTo(Routes.SPLASH) { inclusive = true } }
                })
            }
            composable(Routes.LOGIN) { LoginScreen() }
            composable(Routes.HOME) {
                HomeScreen(
                    onBukaDetail = { nav.navigate(Routes.detail(it)) },
                    onTambah = { nav.navigate(Routes.form()) },
                    onBukaDaftar = { pindahTab(nav, Routes.DAFTAR) },
                    onBukaPengaturan = { nav.navigate(Routes.PENGATURAN) }
                )
            }
            composable(Routes.DAFTAR) {
                DaftarScreen(
                    onBukaDetail = { nav.navigate(Routes.detail(it)) },
                    onTambah = { nav.navigate(Routes.form()) }
                )
            }
            composable(Routes.SIMULASI) { SimulasiScreen() }
            composable(Routes.STATISTIK) { StatistikScreen() }
            composable(Routes.RIWAYAT) { RiwayatScreen(onBukaBeranda = { pindahTab(nav, Routes.HOME) }) }
            composable(
                Routes.DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { e ->
                DetailScreen(
                    id = e.arguments?.getLong("id") ?: 0L,
                    onKembali = { nav.popBackStack() },
                    onUbah = { nav.navigate(Routes.form(it)) }
                )
            }
            composable(
                Routes.FORM,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { e ->
                val id = e.arguments?.getLong("id") ?: 0L
                FormScreen(
                    id = id,
                    onKembali = { nav.popBackStack() },
                    onSelesai = { tersimpan ->
                        if (id == 0L) {
                            // Mata kuliah baru: langsung buka detailnya untuk mengisi nilai
                            nav.navigate(Routes.detail(tersimpan)) {
                                popUpTo(Routes.FORM) { inclusive = true }
                            }
                        } else {
                            nav.popBackStack()
                        }
                    }
                )
            }
            composable(Routes.PENGATURAN) { PengaturanScreen(onKembali = { nav.popBackStack() }) }
        }
    }
}

private fun pindahTab(nav: NavHostController, rute: String) {
    nav.navigate(rute) {
        popUpTo(Routes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun KibasinBottomBar(ruteSaatIni: String?, nav: NavHostController) {
    val k = MaterialTheme.kibas
    val cs = MaterialTheme.colorScheme
    Box(
        Modifier
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(Brush.verticalGradient(listOf(k.headerTop, k.headerBottom)))
    ) {
        NavigationBar(containerColor = Color.Transparent, tonalElevation = 0.dp) {
            tabs.forEach { tab ->
                NavigationBarItem(
                    selected = ruteSaatIni == tab.route,
                    onClick = { if (ruteSaatIni != tab.route) pindahTab(nav, tab.route) },
                    icon = { Icon(tab.ikon, contentDescription = tab.label) },
                    label = { Text(tab.label) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = cs.secondary,
                        selectedTextColor = cs.secondary,
                        indicatorColor = cs.surface,
                        unselectedIconColor = k.onHeader,
                        unselectedTextColor = k.onHeader
                    )
                )
            }
        }
    }
}
