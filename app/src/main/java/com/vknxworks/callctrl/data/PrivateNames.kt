package com.vknxworks.callctrl.data

import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import com.vknxworks.callctrl.BuildConfig
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * Asks ContactCtrl whose number this is when it isn't in the phone's contacts: its private contacts are kept only
 * there. ContactCtrl answers only when "Show private names in CallCtrl" is on in its settings, and only to CallCtrl.
 * The name is shown and never saved.
 */
object PrivateNames {
    private val CONTACTCTRL = "com.vknxworks.contactctrl" + if (BuildConfig.DEBUG) ".debug" else ""
    val uri: Uri = Uri.parse("content://$CONTACTCTRL.names")

    /** SHA-256 of the certificate ContactCtrl's releases are signed with (each Ctrl app has its own key). */
    private val CONTACTCTRL_CERT = "b530d1034250cc75e11d139c263b95c813131f4a8e6d56f04d5cfe808b29b955".hexToByteArray()

    private fun genuine(pm: PackageManager, own: String): Boolean =
        // Test builds of both apps share one key.
        if (BuildConfig.DEBUG) pm.checkSignatures(own, CONTACTCTRL) == PackageManager.SIGNATURE_MATCH
        else pm.hasSigningCertificate(CONTACTCTRL, CONTACTCTRL_CERT, PackageManager.CERT_INPUT_SHA256)

    /** ContactCtrl may have to start first; a call never waits longer than this for it. */
    private const val WAIT_MS = 2_000L
    private val worker = Executors.newCachedThreadPool { r -> Thread(r, "private-names").apply { isDaemon = true } }

    /** The name, or null: no such private contact, not allowed, or no ContactCtrl. Call it off the main thread. */
    fun lookup(context: Context, number: String): String? {
        // The real ContactCtrl: an app that only borrows its name isn't told who calls you.
        if (!genuine(context.packageManager, context.packageName)) return null
        val answer = worker.submit<String?> {
            runCatching {
                context.contentResolver.acquireUnstableContentProviderClient(uri)?.use { it.call("name", number, null)?.getString("name") }
            }.getOrNull()
        }
        return runCatching { answer.get(WAIT_MS, TimeUnit.MILLISECONDS) }.getOrNull()?.takeIf { it.isNotBlank() }?.take(200)
    }
}
