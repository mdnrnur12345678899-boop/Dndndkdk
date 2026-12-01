package com.example.core

internal object SecurityVault {

    // Derived from the expected signature hash:
    // FF891B4F25426D1FC8D3B0CD02C8CEE98A752082A03823489B454195D41A8F3D
    private val CIPHER_KEY = byteArrayOf(
        70, 70, 56, 57, 49, 66, 52, 70, 50, 53, 52, 50, 54, 68, 49, 70,
        67, 56, 68, 51, 66, 48, 67, 68, 48, 50, 67, 56, 67, 69, 69, 57,
        56, 65, 55, 53, 50, 48, 56, 50, 65, 48, 51, 56, 50, 51, 52, 56,
        57, 66, 52, 53, 52, 49, 57, 53, 68, 52, 49, 65, 56, 70, 51, 68
    )

    private fun dec(enc: ByteArray): String {
        val out = ByteArray(enc.size)
        for (i in enc.indices) {
            val b = enc[i].toInt() and 0xFF
            val k = CIPHER_KEY[i % CIPHER_KEY.size].toInt() and 0xFF
            out[i] = (b xor k).toByte()
        }
        return String(out, Charsets.UTF_8)
    }

    private val ENC_BASE_URL = byteArrayOf(46, 50, 76, 73, 66, 120, 27, 105, 65, 92, 80, 80, 67, 61, 84, 52, 46, 77, 47, 71, 39, 66, 110, 54, 83, 31, 42, 89, 48, 44, 43, 23, 12, 41, 3, 27, 72, 85, 74, 93, 108, 82, 92, 76, 28, 92, 70, 95, 22, 35, 68, 92, 27, 71, 8)
    private val ENC_API_KEY = byteArrayOf(20, 5, 112, 108, 115, 9, 113, 31, 10, 7, 0, 10, 4, 117, 2)
    private val ENC_TARGET_IDENTIFY_URL = byteArrayOf(46, 50, 76, 73, 66, 120, 27, 105, 94, 92, 89, 91, 66, 33, 85, 104, 37, 89, 39, 86, 32, 95, 44, 47, 30, 81, 44, 85, 108, 41, 42, 94, 81, 47, 24, 92, 86, 85, 86, 70, 40, 86, 74, 23, 13)
    private val ENC_TARGET_FACEBOOK_URL = byteArrayOf(46, 50, 76, 73, 66, 120, 27, 105, 94, 92, 89, 91, 66, 33, 85, 104, 37, 89, 39, 86, 32, 95, 44, 47, 30, 81, 44, 85, 108, 55, 32, 94, 23, 126)
    private val ENC_TARGET_LIVE_CHECK_URL = byteArrayOf(46, 50, 76, 73, 66, 120, 27, 105, 86, 90, 90, 85, 64, 37, 95, 32, 33, 22, 42, 86, 54, 31, 32, 44, 85, 81, 40, 103, 47, 44, 51, 92, 103, 52, 94, 81, 29)
    private val ENC_ACCOUNTS_CENTER_2FA_URL = byteArrayOf(46, 50, 76, 73, 66, 120, 27, 105, 83, 86, 87, 93, 67, 42, 69, 53, 32, 93, 42, 71, 39, 66, 109, 34, 81, 81, 38, 90, 44, 42, 46, 23, 91, 46, 90, 26, 66, 81, 75, 65, 54, 95, 65, 92, 109, 82, 90, 92, 102, 49, 81, 86, 65, 67, 80, 65, 61, 27, 69, 54, 87, 25, 85, 37, 37, 50, 87, 75)
    private val ENC_M_FB_2FA_SETTINGS_URL = byteArrayOf(46, 50, 76, 73, 66, 120, 27, 105, 95, 27, 82, 83, 85, 33, 83, 41, 44, 83, 106, 80, 45, 93, 108, 55, 85, 81, 54, 74, 42, 49, 60, 22, 10, 39, 86, 86, 29, 67, 93, 70, 52, 64, 28, 81, 92, 71, 70, 87, 22)
    private val ENC_M_FB_PROFILE_URL = byteArrayOf(46, 50, 76, 73, 66, 120, 27, 105, 95, 27, 82, 83, 85, 33, 83, 41, 44, 83, 106, 80, 45, 93, 108, 52, 66, 93, 37, 81, 47, 32, 107, 73, 80, 49)
    private val ENC_TELEGRAM_URL = byteArrayOf(46, 50, 76, 73, 66, 120, 27, 105, 70, 27, 89, 87, 25, 54, 82, 47, 34, 75, 45, 93)
    private val ENC_LIMITED_FB_DOMAIN = byteArrayOf(46, 50, 76, 73, 66, 120, 27, 105, 94, 92, 89, 91, 66, 33, 85, 104, 37, 89, 39, 86, 32, 95, 44, 47, 30, 81, 44, 85)
    private val ENC_HEADER_MAUTH = byteArrayOf(43, 39, 77, 77, 89, 35, 68, 47)
    private val ENC_HEADER_RCHUB = byteArrayOf(30, 107, 106, 122, 121, 23, 118, 107, 121, 112, 109)
    private val ENC_BYPASS_ZERO_BOT = byteArrayOf(108, 104, 66, 92, 67, 45, 25, 36, 93, 65, 26, 93, 68, 35)
    private val ENC_BYPASS_DONGVAN = byteArrayOf(34, 41, 86, 94, 71, 35, 90, 32, 80, 27, 90, 87, 66)
    private val ENC_BYPASS_LIMITED = byteArrayOf(42, 47, 85, 80, 69, 39, 80, 104, 84, 84, 87, 87, 84, 43, 94, 45, 109, 91, 43, 94)
    private val ENC_PKG_NAME = byteArrayOf(37, 41, 85, 23, 67, 33, 26, 50, 93, 90, 88, 65, 24, 50, 3)
    private val ENC_ACCOUNTS_CENTER_KW = byteArrayOf(39, 37, 91, 86, 68, 44, 64, 53, 81, 80, 90, 70, 83, 54)
    private val ENC_TG_HANDLE = byteArrayOf(6, 52, 91, 80, 80, 49, 93, 40)

    val BASE_URL: String get() = dec(ENC_BASE_URL)
    val DEFAULT_API_KEY: String get() = dec(ENC_API_KEY)
    val TARGET_IDENTIFY_URL: String get() = dec(ENC_TARGET_IDENTIFY_URL)
    val TARGET_FACEBOOK_URL: String get() = dec(ENC_TARGET_FACEBOOK_URL)
    val TARGET_LIVE_CHECK_URL: String get() = dec(ENC_TARGET_LIVE_CHECK_URL)
    val ACCOUNTS_CENTER_2FA_URL: String get() = dec(ENC_ACCOUNTS_CENTER_2FA_URL)
    val M_FB_2FA_SETTINGS_URL: String get() = dec(ENC_M_FB_2FA_SETTINGS_URL)
    val M_FB_PROFILE_URL: String get() = dec(ENC_M_FB_PROFILE_URL)
    val TELEGRAM_URL: String get() = dec(ENC_TELEGRAM_URL)
    val LIMITED_FB_DOMAIN: String get() = dec(ENC_LIMITED_FB_DOMAIN)
    val HEADER_MAUTH: String get() = dec(ENC_HEADER_MAUTH)
    val HEADER_RCHUB: String get() = dec(ENC_HEADER_RCHUB)
    val BYPASS_ZERO_BOT: String get() = dec(ENC_BYPASS_ZERO_BOT)
    val BYPASS_DONGVAN: String get() = dec(ENC_BYPASS_DONGVAN)
    val BYPASS_LIMITED: String get() = dec(ENC_BYPASS_LIMITED)
    val EXPECTED_PKG: String get() = dec(ENC_PKG_NAME)
    val ACCOUNTS_CENTER_KEYWORD: String get() = dec(ENC_ACCOUNTS_CENTER_KW)
    val TELEGRAM_HANDLE: String get() = dec(ENC_TG_HANDLE)

    val FB_COOKIE_DOMAINS: List<String> get() = listOf(
        "https://m.facebook.com",
        "https://mbasic.facebook.com",
        "https://www.facebook.com",
        "https://upload.facebook.com",
        ACCOUNTS_CENTER_2FA_URL.substringBefore("/password_and_security"),
        LIMITED_FB_DOMAIN
    )
}
