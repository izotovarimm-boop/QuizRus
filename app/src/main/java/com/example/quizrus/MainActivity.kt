package com.example.quizrus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.quizrus.ui.theme.QuizRusTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QuizRusTheme {
                QuizApp()
            }
        }
    }
}

@Composable
fun QuizApp(
    quizViewModel: QuizViewModel = viewModel()
) {
    val navController = rememberNavController()

    Scaffold { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "start"
        ) {
            composable("start") {
                StartScreen(
                    viewModel = quizViewModel,
                    innerPadding = innerPadding,
                    onStartSuccess = {
                        navController.navigate("questions")
                    }
                )
            }

            composable("questions") {
                QuestionScreen(
                    viewModel = quizViewModel,
                    innerPadding = innerPadding,
                    onQuizFinished = {
                        navController.navigate("result") {
                            popUpTo("start") { inclusive = false }
                        }
                    }
                )
            }

            composable("result") {
                ResultScreen(
                    viewModel = quizViewModel,
                    innerPadding = innerPadding,
                    onRestart = {
                        navController.navigate("start") {
                            popUpTo("start") { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}