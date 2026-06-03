package com.example.lumo

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.lumo.data.repository.AuthRepositoryImpl
import com.example.lumo.domain.usecase.LoginUseCase
import com.example.lumo.domain.usecase.RegisterUseCase
import com.example.lumo.ui.login.LoginScreen
import com.example.lumo.ui.login.LoginViewModel
import com.example.lumo.ui.main.MainScreen
import com.example.lumo.ui.register.RegisterScreen
import com.example.lumo.ui.register.RegisterViewModel

@Composable
fun MainNavigation() {
  val backStack = rememberNavBackStack(Login)
  val authRepository = AuthRepositoryImpl()
  val loginUseCase = LoginUseCase(authRepository)
  val registerUseCase = RegisterUseCase(authRepository)

  NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    entryProvider =
      entryProvider {
        entry<Login> {
          val vm: LoginViewModel = viewModel { LoginViewModel(loginUseCase) }
          LoginScreen(
            viewModel = vm,
            onNavigateToRegister = { backStack.add(Register) },
            onLoginSuccess = { backStack.add(Booking) }
          )
        }
        entry<Register> {
          val vm: RegisterViewModel = viewModel { RegisterViewModel(registerUseCase) }
          RegisterScreen(
            viewModel = vm,
            onNavigateToLogin = { backStack.removeLastOrNull() },
            onRegistrationSuccess = { backStack.add(Booking) }
          )
        }
        entry<Home> {
          MainScreen(onItemClick = { navKey -> backStack.add(navKey) }, modifier = Modifier.safeDrawingPadding().padding(16.dp))
        }
        entry<Booking> {
          com.example.lumo.ui.booking.BookingScreen(
            onNavigateBack = {
              while (backStack.size > 1) {
                backStack.removeLastOrNull()
              }
            }
          )
        }
      },
  )
}


