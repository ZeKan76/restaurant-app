package com.example.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.app.model.SampleData
import com.example.app.ui.auth.AuthScreen
import com.example.app.ui.cart.CartScreen
import com.example.app.ui.home.HomeScreen
import com.example.app.ui.menu.MenuScreen
import com.example.app.ui.profile.ProfileScreen
import com.example.app.ui.theme.AppTheme
import com.example.app.viewmodel.AuthViewModel
import com.example.app.viewmodel.CartViewModel
import android.util.Log
import com.example.app.ui.order.OrderScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("Lifecycle", "MainActivity: onCreate")
        enableEdgeToEdge()
        setContent {
            var themeMode by remember { mutableIntStateOf(0) }
            AppTheme(themeMode = themeMode) {
                RestaurantApp(
                    themeMode = themeMode,
                    onThemeChange = { themeMode = it }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d("Lifecycle", "MainActivity: onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d("Lifecycle", "MainActivity: onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d("Lifecycle", "MainActivity: onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d("Lifecycle", "MainActivity: onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("Lifecycle", "MainActivity: onDestroy")
    }
}

@Composable
fun RestaurantApp(
    themeMode: Int,
    onThemeChange: (Int) -> Unit
) {
    val navController = rememberNavController()
    val cartViewModel: CartViewModel = viewModel()
    val authViewModel: AuthViewModel = viewModel()

    NavHost(navController = navController, startDestination = "home") {

        composable("home") {
            HomeScreen(
                cartViewModel = cartViewModel,
                authViewModel = authViewModel,
                themeMode = themeMode,
                onThemeChange = onThemeChange,
                onCategoryClick = { category ->
                    navController.navigate("menu/${category.id}")
                },
                onCartClick = { navController.navigate("cart") },
                onProfileClick = { navController.navigate("profile") }
            )
        }

        composable("menu/{categoryId}") { backStackEntry ->
            val categoryId = backStackEntry.arguments?.getString("categoryId")?.toInt()
            val category = SampleData.categories.find { it.id == categoryId }
            if (category != null) {
                MenuScreen(
                    category = category,
                    cartViewModel = cartViewModel,
                    onBackClick = { navController.popBackStack() },
                    onCartClick = { navController.navigate("cart") }
                )
            }
        }

        composable("cart") {
            CartScreen(
                cartViewModel = cartViewModel,
                onBackClick = { navController.popBackStack() },
                onOrderClick = { navController.navigate("order") }
            )
        }

        composable("profile") {
            ProfileScreen(
                authViewModel = authViewModel,
                onBackClick = { navController.popBackStack() },
                onLoginClick = { navController.navigate("auth") }
            )
        }

        composable("auth") {
            AuthScreen(
                authViewModel = authViewModel,
                onBackClick = { navController.popBackStack() },
                onAuthSuccess = { navController.popBackStack() }
            )
        }

        composable("order") {
            OrderScreen(
                cartViewModel = cartViewModel,
                onBackClick = { navController.popBackStack() },
                onOrderSuccess = {
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }
    }
}