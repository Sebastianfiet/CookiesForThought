// MainActivity.kt
package com.cookiesforthought

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.cookiesforthought.core.AppModule
import com.cookiesforthought.core.Notify
import com.cookiesforthought.ui.components.AppBottomBar
import com.cookiesforthought.ui.navigation.AppDestination
import com.cookiesforthought.ui.navigation.AppNavGraph
import com.cookiesforthought.ui.navigation.bottomDestinations
import com.cookiesforthought.ui.theme.CookiesForThoughtTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    // Launcher para pedir POST_NOTIFICATIONS (Android 13+)
    private val requestNotifPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* no-op */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Canal de notificaciones (idempotente)
        Notify.createDefaultChannel(this)

        // Permiso de notificaciones en tiempo de ejecución (solo Android 13+)
        if (Build.VERSION.SDK_INT >= 33) {
            val granted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                requestNotifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        // Inicializa DB/Repos/Settings ANTES de renderizar la UI
        lifecycleScope.launch {
            AppModule.init(applicationContext)
            setContent { App() }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun App() {
    CookiesForThoughtTheme {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route
        val isBottomRoute = bottomDestinations.any { it.route == currentRoute }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Cookies For Thought") },
                    navigationIcon = {
                        if (!isBottomRoute) {
                            IconButton(onClick = { navController.navigateUp() }) {
                                Icon(
                                    Icons.AutoMirrored.Outlined.ArrowBack,
                                    contentDescription = "Atrás"
                                )
                            }
                        }
                    },
                    actions = {
                        if (isBottomRoute) {
                            IconButton(
                                onClick = {
                                    navController.navigate(AppDestination.Credits.route) {
                                        launchSingleTop = true
                                    }
                                }
                            ) {
                                Icon(Icons.Outlined.Info, contentDescription = "Créditos")
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (isBottomRoute) AppBottomBar(navController)
            }
        ) { innerPadding ->
            AppNavGraph(
                navController = navController,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

