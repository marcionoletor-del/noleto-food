package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.DeliveryViewModel
import com.example.ui.viewmodel.Screen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val viewModel: DeliveryViewModel = viewModel()
                val currentScreen by viewModel.currentScreen.collectAsState()
                val navigationHistorySize by viewModel.navigationHistorySize.collectAsState()
                val cartItems by viewModel.cartItems.collectAsState()
                val restaurants by viewModel.restaurants.collectAsState()
                
                val cartItemCount = cartItems.sumOf { it.quantity }

                // Graceful Intercept of Hardware back clicks
                BackHandler(enabled = navigationHistorySize > 1) {
                    viewModel.navigateBack()
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        AppBottomNavigation(
                            currentScreen = currentScreen,
                            onNavigate = { viewModel.navigateTo(it) },
                            cartItemCount = cartItemCount
                        )
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (val screen = currentScreen) {
                            is Screen.Home -> {
                                HomeScreen(
                                    viewModel = viewModel,
                                    restaurants = restaurants,
                                    onNavigate = { viewModel.navigateTo(it) }
                                )
                            }
                            is Screen.RestaurantDetail -> {
                                RestaurantDetailScreen(
                                    viewModel = viewModel,
                                    restaurantId = screen.restaurantId,
                                    onNavigate = { viewModel.navigateTo(it) },
                                    onBack = { viewModel.navigateBack() }
                                )
                            }
                            is Screen.ProductDetail -> {
                                ProductDetailScreen(
                                    viewModel = viewModel,
                                    productId = screen.productId,
                                    restaurantId = screen.restaurantId,
                                    onBack = { viewModel.navigateBack() }
                                )
                            }
                            is Screen.Cart -> {
                                CartScreen(
                                    viewModel = viewModel,
                                    onNavigate = { viewModel.navigateTo(it) }
                                )
                            }
                            is Screen.Orders -> {
                                OrdersScreen(
                                    viewModel = viewModel,
                                    onNavigate = { viewModel.navigateTo(it) }
                                )
                            }
                            is Screen.OrderTracking -> {
                                OrderTrackingScreen(
                                    viewModel = viewModel,
                                    orderId = screen.orderId,
                                    onBack = { viewModel.navigateBack() }
                                )
                            }
                            is Screen.Profile -> {
                                ProfileScreen(
                                    viewModel = viewModel,
                                    onNavigate = { viewModel.navigateTo(it) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
