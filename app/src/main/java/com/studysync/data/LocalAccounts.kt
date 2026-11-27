package com.studysync.data

import android.content.Context
import android.content.ContextWrapper
import android.util.Base64
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import java.util.UUID
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Each account owns separate database files, preferences and profile photographs. */
class AccountContext(base: Context, val accountId: String) : ContextWrapper(base) {
    override fun getSharedPreferences(name: String, mode: Int) =
        super.getSharedPreferences(if (accountId == "legacy") name else "${accountId}_$name", mode)

    override fun getFilesDir(): File = if (accountId == "legacy") super.getFilesDir()
        else File(super.getFilesDir(), "accounts/$accountId").apply { mkdirs() }

    fun databaseName(name: String) = if (accountId == "legacy") name else "${accountId}_$name"
}

class LocalAccounts(private val context: Context) {
    private val registry = context.getSharedPreferences("account_registry", Context.MODE_PRIVATE)
    private fun emailKey(email: String) = email.trim().lowercase(Locale.ROOT)
    private fun encode(bytes: ByteArray) = Base64.encodeToString(bytes, Base64.NO_WRAP)
    private fun decode(value: String) = Base64.decode(value, Base64.NO_WRAP)
    private fun hash(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, 210000, 256)
        return try { SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded }
        finally { spec.clearPassword() }
    }

    @Synchronized
    fun register(email: String, password: String): String {
        val key = emailKey(email)
        require(android.util.Patterns.EMAIL_ADDRESS.matcher(key).matches()) { "Enter a valid email." }
        require(password.length in 8..128) { "Use 8–128 password characters." }
        require(!registry.contains("id:$key")) { "An account already exists. Sign in instead." }
        val legacyEmail = context.getSharedPreferences("profile", 0).getString("email", "") ?: ""
        val id = if (!registry.getBoolean("legacyClaimed", false) && key == emailKey(legacyEmail)) "legacy" else UUID.randomUUID().toString()
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val edit = registry.edit().putString("id:$key", id).putString("salt:$key", encode(salt))
            .putString("hash:$key", encode(hash(password, salt)))
        if (id == "legacy") edit.putBoolean("legacyClaimed", true)
        check(edit.commit()) { "Unable to save account." }
        return id
    }

    fun signIn(email: String, password: String): String {
        val key = emailKey(email)
        val id = registry.getString("id:$key", null) ?: error("Email or password is incorrect.")
        val salt = decode(registry.getString("salt:$key", "")!!)
        val expected = decode(registry.getString("hash:$key", "")!!)
        require(MessageDigest.isEqual(expected, hash(password, salt))) { "Email or password is incorrect." }
        return id
    }
}
