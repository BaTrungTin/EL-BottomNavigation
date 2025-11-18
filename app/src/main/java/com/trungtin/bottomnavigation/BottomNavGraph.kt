package com.trungtin.bottomnavigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.trungtin.bottomnavigation.screens.HomeScreen
import com.trungtin.bottomnavigation.screens.NotificationScreen
import com.trungtin.bottomnavigation.screens.ProfileScreen
import com.trungtin.bottomnavigation.screens.SettingsScreen

@Composable
fun BottomNavGraph(navController: NavHostController, modifier: Modifier = Modifier){
    NavHost(
        navController = navController,
        startDestination = BottomBarScreen.Home.route,
        modifier = modifier
    )
    {
        composable(route = BottomBarScreen.Home.route){
            HomeScreen()
        }
        composable(route = BottomBarScreen.Profile.route){
            ProfileScreen()
        }
        composable(route = BottomBarScreen.Settings.route){
            SettingsScreen()
        }
        composable(route = BottomBarScreen.Notification.route){
            NotificationScreen()
        }
    }
}