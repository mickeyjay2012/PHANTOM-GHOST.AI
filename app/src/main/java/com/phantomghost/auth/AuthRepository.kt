package com.phantomghost.auth

/** Authentication boundary. Implement these operations on a trusted server; never verify OTPs in the app. */
interface AuthRepository {
    fun requestEmailCode(username: String, email: String, password: String, callback: (AuthResult) -> Unit)
    fun resendEmailCode(email: String, callback: (AuthResult) -> Unit)
    fun verifyEmailCode(email: String, code: String, callback: (AuthResult) -> Unit)
}

sealed interface AuthResult {
    data object CodeSent : AuthResult
    data class Failure(val message: String) : AuthResult
}

/** Fails closed until production API endpoints and credentials are configured. */
class UnconfiguredAuthRepository : AuthRepository {
    private val unavailable = AuthResult.Failure(
        "Email verification is not connected yet. Configure the secure authentication service before creating an account."
    )

    override fun requestEmailCode(username: String, email: String, password: String, callback: (AuthResult) -> Unit) {
        callback(unavailable)
    }

    override fun resendEmailCode(email: String, callback: (AuthResult) -> Unit) = callback(unavailable)

    override fun verifyEmailCode(email: String, code: String, callback: (AuthResult) -> Unit) = callback(unavailable)
}
