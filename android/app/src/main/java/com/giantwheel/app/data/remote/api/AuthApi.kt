package com.giantwheel.app.data.remote.api

import com.giantwheel.app.data.remote.dto.AuthResponse
import com.giantwheel.app.data.remote.dto.LoginRequest
import com.giantwheel.app.data.remote.dto.RegisterRequest
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("api/auth/register")
    fun register(
        @Body request: RegisterRequest
    ): Call<AuthResponse>

    @POST("api/auth/login")
    fun login(
        @Body request: LoginRequest
    ): Call<AuthResponse>
}
