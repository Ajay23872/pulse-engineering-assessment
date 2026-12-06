
package com.pulse.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.*
import retrofit2.HttpException
import org.json.JSONObject
import java.util.UUID

class PulseViewModel : ViewModel() {

    private val api = RetrofitClient.api

    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.Main
    )

    var phone by mutableStateOf("+910000000001")
    var otp by mutableStateOf("")
    var devOtp by mutableStateOf("")

    var screen by mutableStateOf("login")
        private set

    var balance by mutableStateOf(0)
        private set

    var currentCall by mutableStateOf<CallResponse?>(null)
        private set

    var loading by mutableStateOf(false)
        private set

    var error by mutableStateOf("")
        private set

    private var token = ""
    private var pendingStartRequestId: String? = null
    private var heartbeatJob: Job? = null

    private fun authHeader(): String {
        return "Bearer $token"
    }

    private fun execute(action: suspend () -> Unit) {
        if (loading) return

        loading = true
        error = ""

        scope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = getErrorMessage(e)
            } finally {
                loading = false
            }
        }
    }

    private fun getErrorMessage(e: Exception): String {
        if (e is HttpException) {
            val message = runCatching {
                JSONObject(
                    e.response()?.errorBody()?.string() ?: "{}"
                ).optString("error")
            }.getOrNull()

            return message?.takeIf { it.isNotBlank() }
                ?: "Server error: ${e.code()}"
        }

        return "Connection failed. Check the backend and try again."
    }

    fun requestOtp() = execute {
        val response = api.requestOtp(
            OtpRequest(phone)
        )
        devOtp = response.devCode.orEmpty()
    }

    fun login() = execute {
        val response = api.verifyOtp(
            VerifyOtpRequest(phone, otp)
        )

        token = response.token
        balance = response.balance
        screen = "wallet"
    }

    fun refreshWallet() = execute {
        val response = api.getWallet(authHeader())
        balance = response.balance
    }

    fun topUp() = execute {
        val response = api.topUp(
            authHeader(),
            TopUpRequest(5)
        )

        balance = response.balance
    }

    fun startCall() = execute {
        if (screen != "wallet") return@execute

        val requestId = pendingStartRequestId
            ?: UUID.randomUUID().toString().also {
                pendingStartRequestId = it
            }

        val response = api.startCall(
            authHeader(),
            StartCallRequest("listener-1", requestId)
        )

        pendingStartRequestId = null

        updateCall(response)

        if (response.status == "connected") {
            startHeartbeat()
        }
    }

    private fun updateCall(response: CallResponse) {
        currentCall = response
        balance = response.balance

        screen = if (response.status == "ended") {
            "summary"
        } else {
            "call"
        }
    }

    private fun startHeartbeat() {
        heartbeatJob?.cancel()

        heartbeatJob = scope.launch {
            while (isActive && screen == "call") {

                delay(15000)

                val call = currentCall ?: break

                if (loading) continue

                try {
                    val response = api.heartbeat(
                        authHeader(),
                        call.id
                    )

                    if (screen != "call") break

                    error = ""
                    updateCall(response)

                    if (response.status == "ended") {
                        break
                    }

                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    error = getErrorMessage(e)
                }
            }
        }
    }

    fun endCall() = execute {
        val call = currentCall ?: return@execute

        heartbeatJob?.cancel()

        try {
            val response = api.endCall(
                authHeader(),
                call.id
            )

            updateCall(response)

        } catch (e: Exception) {
            if (screen == "call") {
                startHeartbeat()
            }
            throw e
        }
    }

    fun backToWallet() {
        heartbeatJob?.cancel()
        currentCall = null
        error = ""
        screen = "wallet"
        refreshWallet()
    }

    override fun onCleared() {
        scope.cancel()
        super.onCleared()
    }
}