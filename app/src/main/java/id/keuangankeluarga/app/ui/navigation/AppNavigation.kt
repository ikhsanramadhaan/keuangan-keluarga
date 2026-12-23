package id.keuangankeluarga.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import id.keuangankeluarga.app.ui.screens.*
import id.keuangankeluarga.app.ui.state.MainViewModel
import id.keuangankeluarga.app.ui.theme.EmeraldPrimary
import id.keuangankeluarga.app.ui.theme.EmeraldSoft

sealed class Route(val route: String, val label: String, val icon: ImageVector? = null) {
    data object Dashboard : Route("dashboard", "Dashboard", Icons.Default.Dashboard)
    data object History : Route("history", "Riwayat", Icons.Default.History)
    data object Master : Route("master", "Master", Icons.Default.Settings)
    data object TransactionForm : Route("tx_form", "Transaksi")
    data object YearlyRecap : Route("yearly_recap", "Rekap Tahunan")
}

@Composable
fun AppNavigation(vm: MainViewModel = viewModel()) {
    val navController = rememberNavController()
    val uiState by vm.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearSnackbar()
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val bottomItems = listOf(Route.Dashboard, Route.History, Route.Master)
    val showBottomBar = bottomItems.any { it.route == currentRoute }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = Color.White) {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(Route.Dashboard.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon!!, contentDescription = item.label) },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EmeraldPrimary,
                                selectedTextColor = EmeraldPrimary,
                                indicatorColor = EmeraldSoft
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Route.Dashboard.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Route.Dashboard.route) {
                DashboardScreen(
                    uiState = uiState,
                    onSelectPeriod = { y, m -> vm.selectPeriod(y, m) },
                    onSelectProfile = { p -> vm.selectProfile(p) },
                    onAddTransaction = {
                        vm.setEditingTransaction(null)
                        navController.navigate(Route.TransactionForm.route)
                    },
                    onOpenYearlyRecap = { navController.navigate(Route.YearlyRecap.route) },
                    onOpenMaster = { navController.navigate(Route.Master.route) },
                    onRefresh = { vm.refreshAll() }
                )
            }

            composable(Route.History.route) {
                TransactionsHistoryScreen(
                    uiState = uiState,
                    onAdd = {
                        vm.setEditingTransaction(null)
                        navController.navigate(Route.TransactionForm.route)
                    },
                    onEdit = { tx ->
                        vm.setEditingTransaction(tx)
                        navController.navigate(Route.TransactionForm.route)
                    },
                    onDelete = { id -> vm.deleteTransaction(id) }
                )
            }

            composable(Route.Master.route) {
                MasterBudgetScreen(
                    uiState = uiState,
                    onCreateProfile = { n, r, c -> vm.createProfile(n, r, c) },
                    onUpdateProfile = { id, n, r, c -> vm.updateProfile(id, n, r, c) },
                    onDeleteProfile = { id -> vm.deleteProfile(id) },
                    onCreateCategory = { pid, t, n, amt -> vm.createCategory(pid, t, n, amt) },
                    onUpdateCategory = { id, n, amt -> vm.updateCategory(id, n, amt) },
                    onDeleteCategory = { id -> vm.deleteCategory(id) }
                )
            }

            composable(Route.TransactionForm.route) {
                TransactionFormScreen(
                    uiState = uiState,
                    onSave = { existingId, req ->
                        vm.saveTransaction(existingId, req) {
                            navController.popBackStack()
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Route.YearlyRecap.route) {
                YearlyRecapScreen(
                    uiState = uiState,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
