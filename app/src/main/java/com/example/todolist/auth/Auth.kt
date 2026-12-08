package com.example.todolist.auth

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.NoCredentialException
import com.example.todolist.R
import com.google.android.gms.tasks.Task
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.suspendCancellableCoroutine

class Auth {

    suspend fun signInWithGoogle(context: Context): FirebaseUser {
        val credentialManager = CredentialManager.create(context)
        val credential = try {
            credentialManager.getCredential(context, createRequest(context, true)).credential
        } catch (_: NoCredentialException) {
            credentialManager.getCredential(context, createRequest(context, false)).credential
        }

        check(credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            "Credential Manager did not return a Google ID token."
        }

        val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
        val firebaseCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
        return FirebaseAuth.getInstance()
            .signInWithCredential(firebaseCredential)
            .awaitResult()
            .user
            ?: error("Firebase sign-in completed without returning a user.")
    }

    suspend fun signOut(context: Context) {
        FirebaseAuth.getInstance().signOut()
        CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
    }

    private fun createRequest(context: Context, filterByAuthorizedAccounts: Boolean) =
        GetCredentialRequest.Builder()
            .addCredentialOption(
                GetGoogleIdOption.Builder()
                    .setServerClientId(context.getString(R.string.default_web_client_id))
                    .setFilterByAuthorizedAccounts(filterByAuthorizedAccounts)
                    .build()
            )
            .build()

    private suspend fun Task<AuthResult>.awaitResult(): AuthResult =
        suspendCancellableCoroutine { continuation ->
            addOnCompleteListener { task ->
                if (!continuation.isActive) return@addOnCompleteListener

                if (task.isSuccessful) {
                    continuation.resumeWith(Result.success(task.result))
                } else {
                    continuation.resumeWith(
                        Result.failure(
                            task.exception ?: IllegalStateException("Firebase sign-in failed.")
                        )
                    )
                }
            }
        }
}
