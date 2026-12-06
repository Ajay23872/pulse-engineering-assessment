
package com.pulse.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulse.app.ui.theme.PulseTheme
import java.util.Locale

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val viewModel = ViewModelProvider(this)
            .get(PulseViewModel::class.java)

        setContent {
            PulseTheme {
                PulseApp(viewModel)
            }
        }
    }
}

@Composable
fun PulseApp(vm: PulseViewModel) {

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Pulse",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Connect. Talk. Listen.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(32.dp))

            when (vm.screen) {
                "login" -> LoginScreen(vm)
                "wallet" -> WalletScreen(vm)
                "call" -> CallScreen(vm)
                "summary" -> SummaryScreen(vm)
            }

            if (vm.loading) {
                Spacer(Modifier.height(20.dp))
                CircularProgressIndicator()
            }

            if (vm.error.isNotBlank()) {
                Spacer(Modifier.height(16.dp))

                Text(
                    text = vm.error,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun LoginScreen(vm: PulseViewModel) {

    Text(
        text = "Welcome to Pulse",
        fontSize = 24.sp,
        fontWeight = FontWeight.SemiBold
    )

    Spacer(Modifier.height(24.dp))

    OutlinedTextField(
        value = vm.phone,
        onValueChange = { vm.phone = it },
        label = { Text("Phone number") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Phone
        ),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(12.dp))

    Button(
        onClick = { vm.requestOtp() },
        enabled = !vm.loading,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Request OTP")
    }

    if (vm.devOtp.isNotBlank()) {

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Demo OTP: ${vm.devOtp}",
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
    }

    Spacer(Modifier.height(20.dp))

    OutlinedTextField(
        value = vm.otp,
        onValueChange = { vm.otp = it },
        label = { Text("Enter OTP") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number
        ),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(16.dp))

    Button(
        onClick = { vm.login() },
        enabled = !vm.loading && vm.otp.length == 6,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Login")
    }

    Spacer(Modifier.height(16.dp))

    Text(
        text = "Demo application — no real SMS is sent.",
        fontSize = 12.sp,
        textAlign = TextAlign.Center
    )
}

@Composable
fun WalletScreen(vm: PulseViewModel) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text("Available balance")

            Spacer(Modifier.height(12.dp))

            Text(
                text = "₹${vm.balance}.00",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = { vm.topUp() },
                enabled = !vm.loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Top up ₹5")
            }
        }
    }

    Spacer(Modifier.height(32.dp))

    Text(
        text = "Available Listener",
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(Modifier.height(16.dp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Avatar("A")

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Asha",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Text("₹1 per started minute")

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = { vm.startCall() },
                enabled = !vm.loading && vm.balance > 0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF21865C)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Start Call")
            }

            if (vm.balance == 0) {
                Text(
                    text = "Top up your wallet to start a call",
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun CallScreen(vm: PulseViewModel) {

    val call = vm.currentCall ?: return

    Text(
        text = "Connected",
        color = Color(0xFF21865C),
        fontWeight = FontWeight.Bold
    )

    Spacer(Modifier.height(24.dp))

    Avatar("A")

    Spacer(Modifier.height(16.dp))

    Text(
        text = call.listenerName,
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(Modifier.height(24.dp))

    Text(
        text = formatDuration(call.elapsedSeconds),
        fontSize = 48.sp,
        fontWeight = FontWeight.Bold
    )

    Text(
        text = "Call duration",
        fontSize = 14.sp
    )

    Spacer(Modifier.height(24.dp))

    Text(
        text = "Remaining balance: ₹${call.balance}",
        fontSize = 20.sp
    )

    Text(
        text = "Total charged: ₹${call.totalCharged}",
        fontSize = 16.sp
    )

    Spacer(Modifier.height(12.dp))

    Text(
        text = "Updated by server every 15 seconds",
        fontSize = 12.sp
    )

    Spacer(Modifier.height(32.dp))

    Button(
        onClick = { vm.endCall() },
        enabled = !vm.loading,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFD32F2F)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        Text("End Call")
    }

    Spacer(Modifier.height(16.dp))

    Text(
        text = "Simulated audio call",
        fontSize = 12.sp
    )
}

@Composable
fun SummaryScreen(vm: PulseViewModel) {

    val call = vm.currentCall ?: return

    Text(
        text = "Call Ended",
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(Modifier.height(12.dp))

    Text(
        text = if (
            call.endReason == "insufficient_balance"
        ) {
            "Your wallet balance reached zero."
        } else {
            "You ended the call."
        },
        textAlign = TextAlign.Center
    )

    Spacer(Modifier.height(24.dp))

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {

            SummaryRow("Listener", call.listenerName)

            Spacer(Modifier.height(16.dp))

            SummaryRow(
                "Duration",
                formatDuration(call.elapsedSeconds)
            )

            Spacer(Modifier.height(16.dp))

            SummaryRow(
                "Billed minutes",
                call.chargedMinutes.toString()
            )

            Spacer(Modifier.height(16.dp))

            SummaryRow(
                "Total charged",
                "₹${call.totalCharged}"
            )

            Spacer(Modifier.height(16.dp))

            SummaryRow(
                "Remaining balance",
                "₹${call.balance}"
            )
        }
    }

    Spacer(Modifier.height(24.dp))

    Button(
        onClick = { vm.backToWallet() },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Back to Wallet")
    }
}

@Composable
fun SummaryRow(label: String, value: String) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement =
            Arrangement.SpaceBetween
    ) {

        Text(label)

        Text(
            text = value,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun Avatar(letter: String) {

    Surface(
        modifier = Modifier.size(90.dp),
        shape = RoundedCornerShape(45.dp),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {

        Box(
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = letter,
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

fun formatDuration(seconds: Int): String {

    return String.format(
        Locale.US,
        "%02d:%02d",
        seconds / 60,
        seconds % 60
    )
}
