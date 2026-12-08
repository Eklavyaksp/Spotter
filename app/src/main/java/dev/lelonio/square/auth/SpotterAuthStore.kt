package dev.lelonio.square.auth

import android.content.Context
import android.app.Activity
import androidx.credentials.CreatePublicKeyCredentialRequest
import androidx.credentials.CreatePublicKeyCredentialResponse
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetPublicKeyCredentialOption
import androidx.credentials.PublicKeyCredential
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dev.lelonio.square.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

/**
 * Spotter's app account, separate from whichever music service is selected.
 *
 * Supabase Auth is used for registration and sign-in only. The publishable key
 * is a client key; no service-role credential is shipped in the app. Sessions
 * are kept in Android's encrypted preferences and refreshed when the app opens.
 */
class SpotterAuthStore(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = EncryptedSharedPreferences.create(
        appContext,
        "spotter_auth",
        MasterKey.Builder(appContext).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )
    private val http = OkHttpClient()
    private val url = BuildConfig.SUPABASE_URL.trimEnd('/')
    private val key = BuildConfig.SUPABASE_PUBLISHABLE_KEY

    /** Returns the email when sign-up immediately creates a session. */
    suspend fun register(email: String, password: String, fullName: String = ""): String? {
        val appReturn = android.net.Uri.encode("spotter://open/auth/signup")
        val result = post(
            "/auth/v1/signup?redirect_to=$appReturn",
            JSONObject()
                .put("email", email)
                .put("password", password)
                .put("data", JSONObject().put("full_name", fullName.trim())),
        )
        val accessToken = result.optString("access_token")
        if (accessToken.isBlank()) return null // Confirmation email is required.
        val session = sessionFrom(result, email)
        save(session)
        return session.email
    }

    /** Confirms signup when Supabase returns its email link to Spotter. */
    suspend fun verifySignupLink(tokenHash: String): String {
        val result = post(
            "/auth/v1/verify",
            JSONObject().put("type", "signup").put("token_hash", tokenHash),
        )
        val session = sessionFrom(result, "")
        save(session)
        return session.email
    }

    /** Supabase sends a password reset message to the account email. */
    suspend fun requestPasswordReset(email: String) {
        val appReturn = android.net.Uri.encode("spotter://open/auth/recovery")
        post("/auth/v1/recover?redirect_to=$appReturn", JSONObject().put("email", email))
    }

    /** Verifies the hashed recovery token when an email link returns to the app. */
    suspend fun verifyRecoveryLink(tokenHash: String): String {
        val result = post(
            "/auth/v1/verify",
            JSONObject().put("type", "recovery").put("token_hash", tokenHash),
        )
        val session = sessionFrom(result, "")
        save(session)
        return session.email
    }

    /** Restores the short recovery session Supabase returns after a confirmed email link. */
    suspend fun acceptEmailLinkSession(accessToken: String, refreshToken: String): String {
        val email = runCatching {
            val payload = accessToken.split('.').getOrNull(1) ?: return@runCatching ""
            val decoded = android.util.Base64.decode(
                payload,
                android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING,
            )
            JSONObject(String(decoded, Charsets.UTF_8)).optString("email")
        }.getOrDefault("")
        val session = sessionFrom(
            JSONObject()
                .put("access_token", accessToken)
                .put("refresh_token", refreshToken)
                .put("expires_in", 3600)
                .put("user", JSONObject().put("email", email)),
            email,
        )
        save(session)
        return session.email
    }

    /** Changes the password using the recovery session returned by the OTP check. */
    suspend fun updatePassword(password: String) {
        val session = savedSession() ?: throw SpotterAuthException("Your recovery session expired. Request a new code.")
        val token = session.optString("access_token")
        if (token.isBlank()) throw SpotterAuthException("Your recovery session expired. Request a new code.")
        withContext(Dispatchers.IO) {
            executeBlocking("/auth/v1/user", JSONObject().put("password", password), token, "PUT")
        }
    }

    /** Starts the native Android passkey registration ceremony for the signed-in user. */
    suspend fun registerPasskey(activity: Activity): String {
        val session = savedSession() ?: throw SpotterAuthException("Sign in again before setting up a passkey.")
        val token = session.optString("access_token")
        val options = post("/auth/v1/passkeys/registration/options", JSONObject(), token)
        val credential = CredentialManager.create(activity).createCredential(
            activity,
            CreatePublicKeyCredentialRequest(options.getJSONObject("options").toString()),
        ) as? CreatePublicKeyCredentialResponse
            ?: throw SpotterAuthException("Passkey setup was cancelled.")
        val verified = post(
            "/auth/v1/passkeys/registration/verify",
            JSONObject()
                .put("challenge_id", options.getString("challenge_id"))
                .put("credential", JSONObject(credential.registrationResponseJson)),
            token,
        )
        return verified.optString("friendly_name").ifBlank { "This device" }
    }

    /** Uses Android Credential Manager for discoverable passkey sign-in. */
    suspend fun signInWithPasskey(activity: Activity): String {
        val options = post("/auth/v1/passkeys/authentication/options", JSONObject())
        val response = CredentialManager.create(activity).getCredential(
            activity,
            GetCredentialRequest(
                listOf(GetPublicKeyCredentialOption(options.getJSONObject("options").toString())),
            ),
        )
        val credential = response.credential as? PublicKeyCredential
            ?: throw SpotterAuthException("Choose a passkey to continue.")
        val result = post(
            "/auth/v1/passkeys/authentication/verify",
            JSONObject()
                .put("challenge_id", options.getString("challenge_id"))
                .put("credential", JSONObject(credential.authenticationResponseJson)),
        )
        val session = sessionFrom(result, "")
        save(session)
        return session.email
    }

    suspend fun signIn(email: String, password: String): String {
        val result = post(
            "/auth/v1/token?grant_type=password",
            JSONObject().put("email", email).put("password", password),
        )
        val session = sessionFrom(result, email)
        save(session)
        return session.email
    }

    suspend fun restoreSession(): String? {
        val encoded = preferences.getString(KEY_SESSION, null) ?: return null
        val saved = runCatching { JSONObject(encoded) }.getOrNull() ?: run {
            clear()
            return null
        }
        val email = saved.optString("email")
        val expiry = saved.optLong("expires_at", 0L)
        if (email.isBlank()) {
            clear()
            return null
        }
        if (expiry > System.currentTimeMillis() + EXPIRY_SKEW_MS) return email

        val refreshToken = saved.optString("refresh_token")
        if (refreshToken.isBlank()) {
            clear()
            return null
        }
        return runCatching {
            withContext(Dispatchers.IO) {
                val result = executeBlocking(
                    "/auth/v1/token?grant_type=refresh_token",
                    JSONObject().put("refresh_token", refreshToken),
                )
                val session = sessionFrom(result, email)
                save(session)
                session.email
            }
        }.getOrElse {
            clear()
            null
        }
    }

    suspend fun signOut() {
        val session = runCatching {
            preferences.getString(KEY_SESSION, null)?.let(::JSONObject)
        }.getOrNull()
        val token = session?.optString("access_token").orEmpty()
        if (token.isNotBlank()) {
            runCatching {
                withContext(Dispatchers.IO) {
                    executeBlocking("/auth/v1/logout", JSONObject(), bearer = token)
                }
            }
        }
        clear()
    }

    private suspend fun post(path: String, body: JSONObject, bearer: String? = null): JSONObject =
        withContext(Dispatchers.IO) { executeBlocking(path, body, bearer) }

    private fun executeBlocking(path: String, body: JSONObject, bearer: String? = null, method: String = "POST"): JSONObject {
        val request = Request.Builder()
            .url("${url}${path}")
            .header("apikey", key)
            .header("Accept", "application/json")
            .apply { bearer?.let { header("Authorization", "Bearer $it") } }
            .method(method, body.toString().toRequestBody(JSON_MEDIA_TYPE))
            .build()
        http.newCall(request).execute().use { response ->
            val payload = response.body?.string().orEmpty()
            val json = runCatching { JSONObject(payload) }.getOrElse { JSONObject() }
            if (!response.isSuccessful) {
                val errorCode = json.optString("error_code")
                    .ifBlank { json.optString("code") }
                if (errorCode == "over_email_send_rate_limit") {
                    throw SpotterAuthException(
                        "Supabase has temporarily reached this project's email limit. Wait for it to reset. " +
                            "The project owner can enable reliable delivery in Supabase Dashboard → Authentication → Emails → SMTP Settings.",
                    )
                }
                val message = json.optString("msg")
                    .ifBlank { json.optString("message") }
                    .ifBlank { json.optString("error_description") }
                    .ifBlank { json.optString("error") }
                    .ifBlank { "Request failed (${response.code})" }
                throw SpotterAuthException(message)
            }
            return json
        }
    }

    private fun savedSession(): JSONObject? = runCatching {
        preferences.getString(KEY_SESSION, null)?.let(::JSONObject)
    }.getOrNull()

    private fun sessionFrom(json: JSONObject, fallbackEmail: String): Session {
        val access = json.optString("access_token")
        if (access.isBlank()) throw SpotterAuthException("No sign-in session was returned.")
        val user = json.optJSONObject("user")
        val email = user?.optString("email")?.takeIf { it.isNotBlank() } ?: fallbackEmail
        val expiresIn = json.optLong("expires_in", 3600L).coerceAtLeast(60L)
        return Session(
            email = email,
            accessToken = access,
            refreshToken = json.optString("refresh_token"),
            expiresAt = System.currentTimeMillis() + expiresIn * 1000L,
        )
    }

    private fun save(session: Session) {
        val json = JSONObject()
            .put("email", session.email)
            .put("access_token", session.accessToken)
            .put("refresh_token", session.refreshToken)
            .put("expires_at", session.expiresAt)
        check(preferences.edit().putString(KEY_SESSION, json.toString()).commit()) {
            "Could not save the encrypted Spotter session."
        }
    }

    private fun clear() {
        preferences.edit().remove(KEY_SESSION).commit()
    }

    private data class Session(
        val email: String,
        val accessToken: String,
        val refreshToken: String,
        val expiresAt: Long,
    )

    class SpotterAuthException(message: String) : Exception(message)

    companion object {
        private const val KEY_SESSION = "session"
        private const val EXPIRY_SKEW_MS = 60_000L
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}
