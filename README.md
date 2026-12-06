
# Pulse - Mobile and Backend Engineering Assessment

Assessment No: KNV-ENG-2026-001

## Project Overview

Pulse is a simulated paid audio-call application that allows a caller to communicate with a seeded listener using wallet credits.

Calls are billed at ₹1 per started minute. The backend is the source of truth for wallet balance, billing and call status. No real audio or payment services are integrated.

## Technology Stack

- Android: Kotlin and Jetpack Compose
- Backend: Node.js, TypeScript and Express
- Storage: In-memory data store
- API Integration: Retrofit and Gson
- Asynchronous Operations: Kotlin Coroutines
- Testing: Vitest and Supertest

## Prerequisites

- Node.js LTS
- npm
- Android Studio
- Android SDK
- Android Emulator

## Backend Setup

Open a terminal in the backend directory:

    cd backend
    npm install
    npm run dev

The backend runs on port 3000.

Health check:

    http://localhost:3000/health

## Android Setup

1. Open the android folder in Android Studio.
2. Complete Gradle synchronization.
3. Start an Android emulator.
4. Ensure the backend is running.
5. Run the application.

The Android emulator connects to the backend using:

    http://10.0.2.2:3000/

## Test Account

- Caller phone: +910000000001
- Initial wallet balance: ₹0
- Listener: Asha
- Listener ID: listener-1
- Billing rate: ₹1 per started minute

Request an OTP from the login screen. The generated OTP is displayed in development mode.

## Application Flow

1. Enter the seeded phone number.
2. Request and verify the mock OTP.
3. Top up the wallet with ₹5.
4. Start a simulated call with Asha.
5. Observe the duration and wallet balance.
6. End the call manually or allow automatic termination when the balance reaches zero.
7. Review the call summary.

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /health | Backend health check |
| POST | /auth/otp/request | Request mock OTP |
| POST | /auth/otp/verify | Verify OTP |
| GET | /wallet | Retrieve wallet balance |
| POST | /wallet/topups | Mock wallet top-up |
| POST | /calls | Start a call |
| POST | /calls/:id/heartbeat | Update billing |
| POST | /calls/:id/end | End a call |

Wallet and call endpoints require a Bearer authentication token.

The start-call endpoint also accepts a request_id for retry protection.

## Billing Logic

The first rupee is deducted immediately when a call connects.

The server calculates the required charge using its own clock and the number of previously billed minutes.

- A call lasting up to 60 seconds costs ₹1.
- A 61-second call costs ₹2.
- Multiple heartbeats within the same billing minute do not result in duplicate charges.
- The wallet balance cannot become negative.
- Calls automatically terminate when the balance reaches zero.
- Repeated end-call requests do not create additional charges.

The Android client sends a heartbeat approximately every 15 seconds and displays the values returned by the backend.

## Automated Tests

Navigate to the backend directory:

    npm test

Run TypeScript validation:

    npx tsc --noEmit

Test coverage includes:

- Duplicate heartbeat protection
- Automatic termination at zero balance
- 61-second call billing
- Duplicate active-call prevention
- Insufficient balance validation
- Repeated end-call protection
- Unauthorized wallet access
- Exact 60-second billing
- Delayed heartbeat handling
- Duplicate start-request protection

## Known Limitations

- Audio communication is simulated.
- Wallet top-ups are mocked.
- In-memory data resets when the backend restarts.
- Local HTTP communication is intended for development.
- Billing is processed through call requests and heartbeats.
- A separate server-side timeout mechanism for abandoned calls is not implemented.

## Deliverables

- Android application source code
- Backend source code
- Automated tests
- README.md
- NOTES.md
- Demo video
