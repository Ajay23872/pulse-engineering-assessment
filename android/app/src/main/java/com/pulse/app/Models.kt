
package com.pulse.app

data class OtpRequest(
    val phone: String
)

data class OtpResponse(
    val message: String,
    val expiresIn: Int,
    val devCode: String?
)

data class VerifyOtpRequest(
    val phone: String,
    val code: String
)

data class LoginResponse(
    val message: String,
    val token: String,
    val userId: String,
    val balance: Int
)

data class WalletResponse(
    val balance: Int,
    val currency: String
)

data class TopUpRequest(
    val amount: Int
)

data class TopUpResponse(
    val message: String,
    val amount: Int,
    val balance: Int,
    val currency: String
)

data class StartCallRequest(
    val listener_id: String,
    val request_id: String
)

data class CallResponse(
    val id: String,
    val listenerId: String,
    val listenerName: String,
    val status: String,
    val elapsedSeconds: Int,
    val chargedMinutes: Int,
    val totalCharged: Int,
    val balance: Int,
    val endReason: String?
)