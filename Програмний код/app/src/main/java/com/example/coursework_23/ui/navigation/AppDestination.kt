package com.example.coursework_23.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppDestination(
    val route: String,
    val labelUk: String,
    val icon: ImageVector
) {
    Menu("menu", "Меню", Icons.Filled.RestaurantMenu),
    Cart("cart", "Кошик", Icons.Filled.ShoppingCart),
    Orders("orders", "Замовлення", Icons.AutoMirrored.Filled.ReceiptLong),
    Discover("discover", "Ідеї", Icons.Filled.Explore),
    Profile("profile", "Профіль", Icons.Filled.Person);

    companion object {
        val bottomItems: List<AppDestination>
            get() = entries
    }
}
