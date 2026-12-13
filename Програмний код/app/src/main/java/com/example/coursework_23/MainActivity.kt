package com.example.coursework_23

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coursework_23.ui.navigation.AppNavGraph
import com.example.coursework_23.ui.theme.CourseWork_23Theme
import com.example.coursework_23.ui.viewmodel.FoodDeliveryViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CourseWork_23Theme {
                val deliveryViewModel: FoodDeliveryViewModel = viewModel()
                AppNavGraph(viewModel = deliveryViewModel)
            }
        }
    }
}
