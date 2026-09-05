package com.servicesphere.appcheck

import com.google.firebase.appcheck.FirebaseAppCheck
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * Proves that the SDK can obtain a token before a backup/sync request is issued.
 * The Firebase Firestore and Storage SDKs attach that token themselves; never log it.
 */
object AppCheckTokenVerifier {
    suspend fun requireToken() {
        val token = FirebaseAppCheck.getInstance().getAppCheckToken(false).awaitAppCheck()
        check(token.token.isNotBlank()) { "Firebase App Check did not return a token." }
    }
}

private suspend fun <T> com.google.android.gms.tasks.Task<T>.awaitAppCheck(): T = suspendCancellableCoroutine { continuation ->
    addOnSuccessListener { continuation.resume(it, onCancellation = {}) }
    addOnFailureListener { continuation.resumeWith(Result.failure(it)) }
}
