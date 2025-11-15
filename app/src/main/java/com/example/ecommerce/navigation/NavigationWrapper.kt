package com.example.ecommerce.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ecommerce.HomeScreen
import com.example.ecommerce.LoginScreen

@Composable
fun NavigationWrapper() {
    val navCtrl = rememberNavController()

    NavHost(navController = navCtrl, startDestination = Login) {
        composable<Login> {
            LoginScreen { userName ->
                navCtrl.navigate(Home(name = userName))
            }
        }

        composable<Home> { entry ->
            val userName = entry.arguments?.getString("name") ?: "Usuario"
            HomeScreen(username = userName) {
                navCtrl.navigate(Login)
            }
        }
    }
}