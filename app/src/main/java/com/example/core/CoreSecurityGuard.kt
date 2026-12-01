package com.example.core

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import java.security.MessageDigest

internal object CoreSecurityGuard {

    private const val EXPECTED_CERT_SHA256 = "FF891B4F25426D1FC8D3B0CD02C8CEE98A752082A03823489B454195D41A8F3D"

    @Volatile
    private var verifiedState = false

    @Synchronized
    fun verifyIntegrity(context: Context): Boolean {
        if (verifiedState) return true
        val safeContext = context.applicationContext ?: context

        // 1. Package Name Verification
        if (safeContext.packageName != SecurityVault.EXPECTED_PKG) {
            triggerFatalExit()
            return false
        }

        // 2. Anti-proxy / Dynamic Proxy Hook Check (SignatureKiller / NP-Manager detection)
        val pm = safeContext.packageManager
        if (java.lang.reflect.Proxy.isProxyClass(pm.javaClass)) {
            triggerFatalExit()
            return false
        }

        // 3. Known Hook Framework Stack Tracing
        val threadStack = Thread.currentThread().stackTrace
        for (el in threadStack) {
            val cls = el.className.lowercase()
            if (cls.contains("substrate") || cls.contains("xposed") || cls.contains("lsposed") ||
                cls.contains("frida") || cls.contains("de.robv.android.xposed") || cls.contains("signaturekiller") ||
                cls.contains("bin.mt.signature") || cls.contains("npmanager")) {
                triggerFatalExit()
                return false
            }
        }

        // 4. Cryptographic APK Signature Verification
        val validSig = runCatching {
            val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val pi = pm.getPackageInfo(safeContext.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
                val si = pi.signingInfo
                if (si != null) {
                    if (si.hasMultipleSigners()) si.apkContentsSigners else si.signingCertificateHistory
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(safeContext.packageName, PackageManager.GET_SIGNATURES).signatures
                }
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(safeContext.packageName, PackageManager.GET_SIGNATURES).signatures
            }
            if (signatures.isNullOrEmpty()) return@runCatching false

            var match = false
            for (sig in signatures) {
                val md = MessageDigest.getInstance("SHA-256")
                val digest = md.digest(sig.toByteArray())
                val hex = digest.joinToString("") { "%02X".format(it) }
                if (hex.equals(EXPECTED_CERT_SHA256, ignoreCase = true)) {
                    match = true
                    break
                }
            }
            match
        }.getOrDefault(false)

        if (!validSig) {
            triggerFatalExit()
            return false
        }

        verifiedState = true
        return true
    }

    private fun triggerFatalExit() {
        try {
            Process.killProcess(Process.myPid())
        } catch (_: Throwable) {}
        try {
            System.exit(0)
        } catch (_: Throwable) {}
    }

    fun decryptVault(encryptedB64: String): String {
        return runCatching {
            val bytes = android.util.Base64.decode(encryptedB64, android.util.Base64.DEFAULT)
            val keyBytes = EXPECTED_CERT_SHA256.toByteArray(Charsets.UTF_8)
            val out = ByteArray(bytes.size)
            for (i in bytes.indices) {
                out[i] = (bytes[i].toInt() xor keyBytes[i % keyBytes.size].toInt()).toByte()
            }
            String(out, Charsets.UTF_8)
        }.getOrDefault("")
    }
}
