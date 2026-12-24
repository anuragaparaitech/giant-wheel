package com.giantwheel.app.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.giantwheel.app.core.storage.TokenStorage
import com.giantwheel.app.data.remote.api.AuthApi
import com.giantwheel.app.data.remote.dto.LoginRequest
import com.giantwheel.app.data.remote.dto.RegisterRequest
import com.giantwheel.app.feature.auth.login.LoginScreen
import com.giantwheel.app.feature.auth.register.RegisterScreen
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@Composable
fun NavGraph(
    authApi: AuthApi,
    tokenStorage: TokenStorage
) {
    val navController = rememberNavController()
    val context = androidx.compose.ui.platform.LocalContext.current

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginClick = { email, password ->
                    authApi.login(LoginRequest(email, password))
                        .enqueue(object : Callback<com.giantwheel.app.data.remote.dto.AuthResponse> {
                            override fun onResponse(
                                call: Call<com.giantwheel.app.data.remote.dto.AuthResponse>,
                                response: Response<com.giantwheel.app.data.remote.dto.AuthResponse>
                            ) {
                                if (response.isSuccessful && response.body() != null) {
                                    tokenStorage.saveAccessToken(response.body()!!.token)
                                    Toast.makeText(context, "Login successful", Toast.LENGTH_SHORT).show()
                                    navController.navigate(Routes.HOME) {
                                        popUpTo(Routes.LOGIN) { inclusive = true }
                                    }
                                } else {
                                    Toast.makeText(context, "Login failed: ${response.code()}", Toast.LENGTH_LONG).show()
                                }
                            }

                            override fun onFailure(
                                call: Call<com.giantwheel.app.data.remote.dto.AuthResponse>,
                                t: Throwable
                            ) {
                                Toast.makeText(context, "Network error: ${t.message}", Toast.LENGTH_LONG).show()
                            }
                        })
                },
                onRegisterClick = {
                    navController.navigate(Routes.REGISTER)
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterClick = { name, email, password ->
                    authApi.register(RegisterRequest(name, email, password))
                        .enqueue(object : Callback<com.giantwheel.app.data.remote.dto.AuthResponse> {
                            override fun onResponse(
                                call: Call<com.giantwheel.app.data.remote.dto.AuthResponse>,
                                response: Response<com.giantwheel.app.data.remote.dto.AuthResponse>
                            ) {
                                if (response.isSuccessful && response.body() != null) {
                                    tokenStorage.saveAccessToken(response.body()!!.token)
                                    Toast.makeText(context, "Registration successful", Toast.LENGTH_SHORT).show()
                                    navController.navigate(Routes.HOME) {
                                        popUpTo(Routes.LOGIN) { inclusive = true }
                                    }
                                } else {
                                    Toast.makeText(context, "Registration failed: ${response.code()}", Toast.LENGTH_LONG).show()
                                }
                            }

                            override fun onFailure(
                                call: Call<com.giantwheel.app.data.remote.dto.AuthResponse>,
                                t: Throwable
                            ) {
                                Toast.makeText(context, "Network error: ${t.message}", Toast.LENGTH_LONG).show()
                            }
                        })
                },
                onLoginClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.HOME) {
            // Home screen will be implemented separately.
        }
    }
}
