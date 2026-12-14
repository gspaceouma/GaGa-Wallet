package app.gagafinance.android.data

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Thin client-side Firebase boundary.
 *
 * Firebase is considered available only when the native Android app has been registered
 * in the Firebase project and its google-services.json has been added to the app module.
 * This class never uses Firebase Admin credentials or bypasses Firestore Security Rules.
 */
object FirebaseClient {
    private val allowedCollections = setOf(
        "transactions",
        "budgets",
        "loans",
        "assets",
        "goals",
        "bills",
        "wallet_txns",
        "people",
        "people_txns"
    )

    fun isConfigured(context: Context): Boolean =
        FirebaseApp.getApps(context).any { it.name == FirebaseApp.DEFAULT_APP_NAME }

    fun currentUser(context: Context): FirebaseUser? =
        authOrNull(context)?.currentUser

    fun signIn(
        context: Context,
        email: String,
        password: String,
        onComplete: (Result<FirebaseUser>) -> Unit
    ) {
        val auth = authOrNull(context)
        if (auth == null) {
            onComplete(Result.failure(IllegalStateException(NATIVE_CONFIG_REQUIRED)))
            return
        }
        auth.signInWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                val user = if (task.isSuccessful) task.result?.user else null
                if (user != null) {
                    onComplete(Result.success(user))
                } else {
                    onComplete(Result.failure(task.exception ?: IllegalStateException("Sign-in failed.")))
                }
            }
    }

    fun createAccount(
        context: Context,
        email: String,
        password: String,
        onComplete: (Result<FirebaseUser>) -> Unit
    ) {
        val auth = authOrNull(context)
        if (auth == null) {
            onComplete(Result.failure(IllegalStateException(NATIVE_CONFIG_REQUIRED)))
            return
        }
        auth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                // Task.result may throw when the operation failed; only read it on success.
                val user = if (task.isSuccessful) task.result?.user else null
                if (user != null) {
                    onComplete(Result.success(user))
                } else {
                    onComplete(Result.failure(task.exception ?: IllegalStateException("Account creation failed.")))
                }
            }
    }

    fun sendPasswordReset(
        context: Context,
        email: String,
        onComplete: (Result<Unit>) -> Unit
    ) {
        val auth = authOrNull(context)
        if (auth == null) {
            onComplete(Result.failure(IllegalStateException(NATIVE_CONFIG_REQUIRED)))
            return
        }
        auth.sendPasswordResetEmail(email.trim()).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                onComplete(Result.success(Unit))
            } else {
                onComplete(Result.failure(task.exception ?: IllegalStateException("Password reset request failed.")))
            }
        }
    }

    fun signOut(context: Context) {
        authOrNull(context)?.signOut()
    }

    /**
     * Returns only the signed-in user's own collection reference.
     * Callers must still handle permission errors from Firestore Security Rules.
     */
    fun userCollection(context: Context, collection: String): CollectionReference? {
        if (collection !in allowedCollections) return null
        val uid = currentUser(context)?.uid ?: return null
        return firestoreOrNull(context)?.collection("users")?.document(uid)?.collection(collection)
    }

    fun userProfile(context: Context): DocumentReference? {
        val uid = currentUser(context)?.uid ?: return null
        return firestoreOrNull(context)?.collection("users")?.document(uid)
            ?.collection("profile")?.document("main")
    }

    private fun authOrNull(context: Context): FirebaseAuth? {
        if (!isConfigured(context)) return null
        return FirebaseAuth.getInstance()
    }

    private fun firestoreOrNull(context: Context): FirebaseFirestore? {
        if (!isConfigured(context)) return null
        return FirebaseFirestore.getInstance()
    }

    const val NATIVE_CONFIG_REQUIRED =
        "Native Firebase setup is incomplete. Register the Android app in Firebase and add app/google-services.json."
}
