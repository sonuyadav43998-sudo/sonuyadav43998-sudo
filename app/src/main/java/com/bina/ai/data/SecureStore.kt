package com.bina.ai.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/** API key aur settings encrypted form me store hote hain. */
class SecureStore(ctx: Context) {
    private val prefs = EncryptedSharedPreferences.create(
        ctx,
        "bina_secure",
        MasterKey.Builder(ctx).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun str(key: String, def: String = ""): String = prefs.getString(key, def) ?: def
    fun bool(key: String, def: Boolean): Boolean = prefs.getBoolean(key, def)
    fun put(key: String, v: String) = prefs.edit().putString(key, v).apply()
    fun put(key: String, v: Boolean) = prefs.edit().putBoolean(key, v).apply()
}

class StrPref(private val store: SecureStore, private val key: String, def: String = "") {
    var value by mutableStateOf(store.str(key, def))
        private set

    fun set(v: String) {
        value = v
        store.put(key, v)
    }
}

class BoolPref(private val store: SecureStore, private val key: String, def: Boolean) {
    var value by mutableStateOf(store.bool(key, def))
        private set

    fun set(v: Boolean) {
        value = v
        store.put(key, v)
    }
}
