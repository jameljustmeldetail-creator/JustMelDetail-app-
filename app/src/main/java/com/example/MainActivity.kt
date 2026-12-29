package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.JustMelDetailTheme
import com.example.ui.viewmodel.AiAssistantViewModel
import com.example.ui.viewmodel.AuditAndNewsletterViewModel
import com.example.ui.viewmodel.BookingViewModel
import com.example.util.configureAppCheck

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Home : Screen("home", "Home", Icons.Default.Home)
    data object Services : Screen("services", "Pricing Cards", Icons.Default.ListAlt)
    data object Booking : Screen("booking", "Book 60s", Icons.Default.FlashOn)
    data object AiHost : Screen("ai_host", "AI Assistant", Icons.Default.SupportAgent)
    data object Vault : Screen("vault", "My Vault", Icons.Default.FolderShared)
    data object Audit : Screen("audit", "Audit Menu", Icons.Default.FactCheck)
    data object Newsletter : Screen("newsletter", "Newsletter", Icons.Default.Newspaper)
    data object RigSafety : Screen("rig_safety", "Rig Safety", Icons.Default.VerifiedUser)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            JustMelDetailTheme {
                val bookingViewModel: BookingViewModel = viewModel()
                val aiViewModel: AiAssistantViewModel = viewModel()
                val auditNewsletterViewModel: AuditAndNewsletterViewModel = viewModel()

                var currentRoute by remember { mutableStateOf(Screen.Home.route) }
                var bookingCategory by remember { mutableStateOf("Automotive Fleet") }
                var bookingService by remember { mutableStateOf("Tier 1 Basic Wash") }
                var bookingPrice by remember { mutableDoubleStateOf(80.0) }

                val bottomBarScreens = listOf(
                    Screen.Home,
                    Screen.Services,
                    Screen.Booking,
                    Screen.AiHost,
                    Screen.Vault
                )
                val showBottomBar = currentRoute in bottomBarScreens.map { it.route }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 8.dp
                            ) {
                                bottomBarScreens.forEach { screen ->
                                    NavigationBarItem(
                                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                                        label = { Text(screen.title, fontSize = 10.sp) },
                                        selected = currentRoute == screen.route,
                                        onClick = { currentRoute = screen.route },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(if (showBottomBar) innerPadding else PaddingValues(0.dp))) {
                        when (currentRoute) {
                            Screen.Home.route -> HomeScreen(
                                onNavigateToServices = { currentRoute = Screen.Services.route },
                                onNavigateToBooking = { currentRoute = Screen.Booking.route },
                                onNavigateToAiHost = { currentRoute = Screen.AiHost.route },
                                onNavigateToVault = { currentRoute = Screen.Vault.route },
                                onNavigateToAudit = { currentRoute = Screen.Audit.route },
                                onNavigateToNewsletter = { currentRoute = Screen.Newsletter.route },
                                onNavigateToRigSafety = { currentRoute = Screen.RigSafety.route }
                            )
                            Screen.Services.route -> ServicesScreen(
                                onBookService = { cat, name, price ->
                                    bookingCategory = cat
                                    bookingService = name
                                    bookingPrice = price
                                    currentRoute = Screen.Booking.route
                                }
                            )
                            Screen.Booking.route -> BookingScreen(
                                initialCategory = bookingCategory,
                                initialService = bookingService,
                                initialPrice = bookingPrice,
                                onBookConfirmed = { name, phone, cat, sName, price, loc, date, slot, pay, onSuccess ->
                                    bookingViewModel.bookAppointment(
                                        customerName = name,
                                        phone = phone,
                                        serviceType = cat,
                                        tierOrRate = sName,
                                        price = price,
                                        location = loc,
                                        date = date,
                                        timeSlot = slot,
                                        paymentMethod = pay,
                                        onSuccess = {
                                            onSuccess()
                                            currentRoute = Screen.Vault.route
                                        }
                                    )
                                }
                            )
                            Screen.AiHost.route -> AiAssistantScreen(
                                viewModel = aiViewModel,
                                onNavigateToBooking = { currentRoute = Screen.Booking.route }
                            )
                            Screen.Vault.route -> VaultScreen(
                                viewModel = bookingViewModel,
                                onBookNew = { currentRoute = Screen.Booking.route }
                            )
                            Screen.Audit.route -> AuditScreen(
                                viewModel = auditNewsletterViewModel,
                                onBack = { currentRoute = Screen.Home.route }
                            )
                            Screen.Newsletter.route -> NewsletterScreen(
                                viewModel = auditNewsletterViewModel,
                                onBack = { currentRoute = Screen.Home.route }
                            )
                            Screen.RigSafety.route -> RigSafetyScreen(
                                onBack = { currentRoute = Screen.Home.route }
                            )
                        }
                    }
                }
            }
        }
    }
}
