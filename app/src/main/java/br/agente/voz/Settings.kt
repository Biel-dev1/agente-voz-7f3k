package br.agente.voz

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/** Ajustes do app, guardados criptografados no aparelho. */
class Settings(context: Context) {

    private val prefs: SharedPreferences = run {
        val chave = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "ajustes",
            chave,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    var chaveAnthropic: String
        get() = prefs.getString("chave_anthropic", "") ?: ""
        set(v) = prefs.edit().putString("chave_anthropic", v.trim()).apply()

    var chavePicovoice: String
        get() = prefs.getString("chave_picovoice", "") ?: ""
        set(v) = prefs.edit().putString("chave_picovoice", v.trim()).apply()

    var modelo: String
        get() = prefs.getString("modelo", MODELO_PADRAO) ?: MODELO_PADRAO
        set(v) = prefs.edit().putString("modelo", v.trim().ifEmpty { MODELO_PADRAO }).apply()

    var palavraAtivacao: String
        get() = prefs.getString("palavra", PALAVRA_PADRAO) ?: PALAVRA_PADRAO
        set(v) = prefs.edit().putString("palavra", v.trim().ifEmpty { PALAVRA_PADRAO }).apply()

    /** Um package por item. */
    var appsBloqueados: List<String>
        get() = (prefs.getString("bloqueados", null) ?: BLOQUEADOS_PADRAO.joinToString("\n"))
            .lines().map { it.trim() }.filter { it.isNotEmpty() }
        set(v) = prefs.edit().putString("bloqueados", v.joinToString("\n")).apply()

    companion object {
        const val MODELO_PADRAO = "claude-haiku-5-5"
        const val PALAVRA_PADRAO = "porcupine"

        /** Bancos e carteiras mais comuns no Brasil. Confira os packages dos seus apps. */
        val BLOQUEADOS_PADRAO = listOf(
            "com.nu.production",        // Nubank
            "br.com.intermedium",       // Inter
            "com.itau",                 // Itaú
            "br.com.bb.android",        // Banco do Brasil
            "com.bradesco",             // Bradesco
            "br.com.gabba.Caixa",       // Caixa
            "com.santander.app",        // Santander
            "com.picpay",               // PicPay
            "com.mercadopago.wallet",   // Mercado Pago
        )

        @Volatile private var instancia: Settings? = null
        fun get(context: Context): Settings =
            instancia ?: synchronized(this) {
                instancia ?: Settings(context.applicationContext).also { instancia = it }
            }
    }
}
