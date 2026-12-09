# Authentication and account security

The Android app contains the account-creation and six-digit-code screens, but deliberately does not pretend that email delivery or OTP verification works without a trusted service. `UnconfiguredAuthRepository` fails closed until an authentication backend is connected.

## Required production backend behavior

- Use HTTPS only. Keep email provider/API secrets on the server, never in the APK or repository.
- Hash passwords using a dedicated password-hashing algorithm (for example Argon2id or bcrypt with appropriate parameters); never log or store plaintext passwords.
- Generate cryptographically random, single-use six-digit codes, store only a secure hash, expire them quickly, rate-limit requests and verification attempts, and invalidate after successful use.
- Avoid account-enumeration responses and protect signup/resend endpoints from abuse.
- Issue revocable, short-lived access credentials and refresh credentials; store any device-side secrets with Android Keystore-backed protection.
- Require verified email before creating an active account. Use TLS and consider certificate pinning only with a safe rotation strategy.

## Client status

`AuthRepository` is the integration boundary. Replace `UnconfiguredAuthRepository` with a network implementation only after backend endpoints and threat-model decisions exist. The app does not cache passwords. Voice enrollment is explicitly deferred; no voice sample or biometric template is captured by this milestone.
