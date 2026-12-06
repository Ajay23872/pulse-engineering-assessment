
package com.pulse.app

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @POST("auth/otp/request")
    suspend fun requestOtp(
        @Body request: OtpRequest
    ): OtpResponse

    @POST("auth/otp/verify")
    suspend fun verifyOtp(
        @Body request: VerifyOtpRequest
    ): LoginResponse

    @GET("wallet")
    suspend fun getWallet(
        @Header("Authorization") token: String
    ): WalletResponse

    @POST("wallet/topups")
    suspend fun topUp(
        @Header("Authorization") token: String,
        @Body request: TopUpRequest
    ): TopUpResponse

    @POST("calls")
    suspend fun startCall(
        @Header("Authorization") token: String,
        @Body request: StartCallRequest
    ): CallResponse

    @POST("calls/{id}/heartbeat")
    suspend fun heartbeat(
        @Header("Authorization") token: String,
        @Path("id") callId: String
    ): CallResponse

    @POST("calls/{id}/end")
    suspend fun endCall(
        @Header("Authorization") token: String,
        @Path("id") callId: String
    ): CallResponse
}

object RetrofitClient {

    private const val BASE_URL =
        "http://10.0.2.2:3000/"

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(ApiService::class.java)
    }
}