package com.example.hannahone

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.hannahone.ui.main.MainScreen
import com.example.hannahone.ui.wheel.RandomWheelScreen
import com.example.hannahone.ui.score.ScoreBoardScreen
import com.example.hannahone.ui.settings.SettingScreen

@Composable
fun MainNavigation() {
  val backStack = rememberNavBackStack(Main)

  NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    entryProvider =
      entryProvider {
        entry<Main> {
          MainScreen(onItemClick = { navKey -> backStack.add(navKey) }, modifier = Modifier.fillMaxSize())
        }
        entry<RandomWheel> {
          RandomWheelScreen(onBackClick = { backStack.removeLastOrNull() }, modifier = Modifier.fillMaxSize())
        }
        entry<ScoreBoard> {
          ScoreBoardScreen(onBackClick = { backStack.removeLastOrNull() }, modifier = Modifier.fillMaxSize())
        }
        entry<Settings> {
          SettingScreen(onBackClick = { backStack.removeLastOrNull() }, modifier = Modifier.fillMaxSize())
        }
      },
  )
}
