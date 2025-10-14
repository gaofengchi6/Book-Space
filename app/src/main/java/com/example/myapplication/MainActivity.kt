package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.navigation.NavRoutes
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.navigation.Home

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                ) { innerPadding ->
                    BookReadingApp(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun BookReadingApp(modifier: Modifier = Modifier){
    val verticalScrollState = rememberScrollState()
    val navController = rememberNavController()

    val factory = viewModelFactory {
        initializer { BookViewModel() }
    }
    val viewModel: BookViewModel = viewModel(factory = factory)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(verticalScrollState)
    ){
        Box(
            modifier = Modifier
                .fillMaxSize()
        ){
            NavHost(
                navController = navController,
                startDestination = NavRoutes.Home.route,
                modifier = Modifier
            ) {
                composable(NavRoutes.Home.route){
                    Home(navController = navController, viewModel)
                }
                composable(NavRoutes.Download.route){

                }
                composable(NavRoutes.TableOfContents.route){

                }
                composable(NavRoutes.Search.route){

                }
                composable(NavRoutes.Reading.route){

                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    val bookViewModel : BookViewModel =  viewModel()
    val navController = rememberNavController()
}