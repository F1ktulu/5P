package com.cincop
import android.os.Bundle
import androidx.activity.ComponentActivity; import androidx.activity.compose.setContent
import androidx.compose.material3.*; import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController; import androidx.navigation.compose.NavHost; import androidx.navigation.compose.composable
import androidx.navigation.navArgument; import androidx.navigation.NavType
import dagger.hilt.android.AndroidEntryPoint
@AndroidEntryPoint
class MainActivity: ComponentActivity(){ override fun onCreate(savedInstanceState: Bundle?){ super.onCreate(savedInstanceState); setContent{ com.cincop.ui.theme.AppTheme{ AppRoot() } } } }
@Composable
fun AppRoot(){
  val nav = rememberNavController()
  Scaffold { _ ->
    NavHost(navController = nav, startDestination="home"){
      composable("home"){ com.cincop.ui.home.HomeScreen(nav) }
      composable("detail/{id}", arguments = listOf(navArgument("id"){ type = NavType.LongType })){ back -> com.cincop.ui.detail.PropertyDetailScreen(nav, back.arguments?.getLong("id")?:0L) }
      composable("historic/{year}/{pid}", arguments = listOf(navArgument("year"){type=NavType.IntType}, navArgument("pid"){type=NavType.LongType})){ b ->
        val year = b.arguments?.getInt("year")?: java.time.Year.now().value; val pid = b.arguments?.getLong("pid")?:0L
        com.cincop.ui.history.HistoricPropertyScreen(nav, year, pid)
      }
    }
  }
}