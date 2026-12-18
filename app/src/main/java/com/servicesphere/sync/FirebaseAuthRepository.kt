package com.servicesphere.sync

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInStatusCodes
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.suspendCancellableCoroutine

/** Sign-in failure with a short, user-visible reason (status code included) for diagnosing setup problems. */
class GoogleSignInFailure(val reason: String, cause: Throwable? = null) : Exception(reason, cause)

class FirebaseAuthRepository(private val auth: FirebaseAuth = FirebaseAuth.getInstance()) {
    val signedInEmail: String? get() = auth.currentUser?.email
    val isSignedIn: Boolean get() = auth.currentUser != null
    fun signInIntent(context: Context): Intent = GoogleSignIn.getClient(context, GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestIdToken(context.getString(com.servicesphere.R.string.default_web_client_id).also { require(it.isNotBlank()) { "Google sign-in is not configured for this build." } }).requestEmail().build()).signInIntent

    suspend fun completeGoogleSignIn(data: Intent?): Result<Unit> = runCatching {
        val account = try {
            GoogleSignIn.getSignedInAccountFromIntent(data).getResult(ApiException::class.java)
        } catch (error: ApiException) {
            throw GoogleSignInFailure(describeGoogleStatus(error.statusCode), error)
        } catch (error: Exception) {
            throw GoogleSignInFailure("Google sign-in: ${error.message ?: "unknown error"}", error)
        }
        val idToken = account.idToken ?: throw GoogleSignInFailure("Google returned no ID token (check the web OAuth client in Firebase)")
        try {
            auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
        } catch (error: FirebaseAuthException) {
            throw GoogleSignInFailure("Firebase Auth ${error.errorCode}: ${error.message}", error)
        } catch (error: Exception) {
            // FirebaseNetworkException, App Check/internal FirebaseException, etc. Class names are
            // obfuscated by R8 in release, so always surface the message instead.
            throw GoogleSignInFailure("Firebase sign-in: ${error.message ?: "unknown error"}", error)
        }
        Unit
    }.onFailure { Log.w(TAG, "Google sign-in failed: ${it.message}", it) }

    fun signOut() { GoogleSignIn.getClient(com.servicesphere.data.ServiceLocator.appContext, GoogleSignInOptions.DEFAULT_SIGN_IN).signOut(); auth.signOut() }

    private fun describeGoogleStatus(code: Int): String = when (code) {
        CommonStatusCodes.DEVELOPER_ERROR -> "code 10 DEVELOPER_ERROR: this build's signing SHA-1 is not registered in Firebase for com.servicesphere.app"
        GoogleSignInStatusCodes.SIGN_IN_CANCELLED -> "code 12501: sign-in cancelled"
        GoogleSignInStatusCodes.SIGN_IN_FAILED -> "code 12500: sign-in failed (Google Play services or OAuth consent screen setup)"
        CommonStatusCodes.NETWORK_ERROR -> "code 7: network error"
        else -> "code $code: ${CommonStatusCodes.getStatusCodeString(code)}"
    }

    private companion object { const val TAG = "ServiceSphereSignIn" }
}

private suspend fun <T> com.google.android.gms.tasks.Task<T>.await(): T = suspendCancellableCoroutine { continuation ->
    addOnSuccessListener { continuation.resume(it, onCancellation = {}) }
    addOnFailureListener { continuation.resumeWith(Result.failure(it)) }
}
