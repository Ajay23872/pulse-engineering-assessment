
# Engineering Notes

## Key Design Decisions

### Native Android

I selected Kotlin and Jetpack Compose to build a native Android application with a simple and understandable user interface.

### In-Memory Storage

I used in-memory storage to keep the backend lightweight and avoid unnecessary database configuration within the assessment time limit.

### Server-Side Billing

The backend handles all billing calculations using server timestamps. The Android application only displays the balance, duration and call status returned by the server.

### First-Minute Charging

I chose to deduct ₹1 immediately when the call connects and charge subsequent started minutes based on elapsed server time.

### Duplicate Request Protection

The Android application prevents rapid button taps while a request is being processed.

The backend checks for existing active calls and uses request IDs to prevent duplicate call creation during retries.

### Automated Testing

I used Vitest and Supertest to verify billing boundaries, repeated requests, insufficient wallet balance and automatic call termination.

A simulated server clock allows billing scenarios to be tested without waiting for actual minutes to pass.

## AI-Assisted Development

AI tools were used to assist with implementation, debugging, test cases and documentation.

## AI-Generated Issue Corrected Manually

The initial authentication implementation logged the generated OTP regardless of the environment.

I corrected the OTP logging condition so that the mock OTP is logged only when NODE_ENV is not set to production.

This prevents unnecessary exposure of authentication codes in production logs.

## Future Improvements

- Persistent database storage
- Server-side call timeout mechanism
- HTTPS communication
- More comprehensive network recovery
- Production-grade authentication
