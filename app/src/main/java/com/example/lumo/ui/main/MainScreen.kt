package com.example.lumo.ui.main

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.example.lumo.data.DefaultDataRepository
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.unit.dp
import com.example.lumo.theme.LumoGreenStart
import com.example.lumo.theme.LumoWhite
import com.example.lumo.theme.LumoTheme

@Composable
fun MainScreen(
  onItemClick: (NavKey) -> Unit,
  modifier: Modifier = Modifier,
  viewModel: MainScreenViewModel = viewModel { MainScreenViewModel(DefaultDataRepository()) },
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  when (state) {
    MainScreenUiState.Loading -> {
      // Blank
    }
    is MainScreenUiState.Success -> {
      MainScreen(
        onItemClick = onItemClick,
        data = (state as MainScreenUiState.Success).data,
        modifier = modifier
      )
    }
    is MainScreenUiState.Error -> {
      Text("Error loading data: ${(state as MainScreenUiState.Error).throwable.message}")
    }
  }
}

@Composable
internal fun MainScreen(
  onItemClick: (NavKey) -> Unit,
  data: List<String>,
  modifier: Modifier = Modifier
) {
  Column(modifier, horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
    data.forEach { Greeting(it) }
    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))
    Button(
      onClick = { onItemClick(com.example.lumo.Booking) },
      colors = ButtonDefaults.buttonColors(containerColor = LumoGreenStart)
    ) {
      Text("Iniciar Flujo de Reserva", color = LumoWhite)
    }
  }
}


@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
  Text(text = "Hello $name!", modifier = modifier)
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
  LumoTheme { MainScreen(onItemClick = {}, data = listOf("Android")) }
}

@Preview(showBackground = true, widthDp = 340)
@Composable
fun MainScreenPortraitPreview() {
  LumoTheme { MainScreen(onItemClick = {}, data = listOf("Android")) }
}
