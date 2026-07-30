package com.mova.wallet.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mova.wallet.R
import com.mova.wallet.ui.components.LanguageSwitcher
import com.mova.wallet.ui.wallet.WalletDashboardScreen
import com.mova.wallet.ui.wallet.WalletViewModel
import com.mova.wallet.util.LocaleHelper

private data class Tab(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector
)

private val tabs = listOf(
    Tab("wallet", R.string.tab_wallet, Icons.Outlined.AccountBalanceWallet),
    Tab("activity", R.string.tab_activity, Icons.Outlined.History),
    Tab("profile", R.string.tab_profile, Icons.Outlined.Person)
)

@Composable
fun MovaApp(walletViewModel: WalletViewModel) {
    var language by remember { mutableStateOf(LocaleHelper.currentLanguage()) }
    val baseContext = LocalContext.current
    val localizedContext = remember(language) { LocaleHelper.wrap(baseContext, language) }

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedContext.resources.configuration
    ) {
        val navController = rememberNavController()
        val backStack by navController.currentBackStackEntryAsState()
        val currentRoute = backStack?.destination?.route

        Column(Modifier.fillMaxSize()) {
            LanguageSwitcher(
                selectedLanguage = language,
                onLanguageSelected = { lang ->
                    if (lang != language) {
                        LocaleHelper.setLanguage(lang)
                        language = lang
                    }
                }
            )

            Scaffold(
                modifier = Modifier.weight(1f),
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    NavigationBar {
                        tabs.forEach { tab ->
                            val label = stringResource(tab.labelRes)
                            NavigationBarItem(
                                selected = currentRoute == tab.route,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = label) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            ) { padding ->
                NavHost(
                    navController = navController,
                    startDestination = "wallet",
                    modifier = Modifier.padding(padding)
                ) {
                    composable("wallet") {
                        WalletDashboardScreen(viewModel = walletViewModel)
                    }
                    composable("activity") {
                        ComingSoon(
                            title = stringResource(R.string.activity_title),
                            note = stringResource(R.string.activity_placeholder)
                        )
                    }
                    composable("profile") {
                        ComingSoon(
                            title = stringResource(R.string.profile_title),
                            note = stringResource(R.string.profile_placeholder)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ComingSoon(title: String, note: String) {
    Box(
        Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            Text(
                note,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
