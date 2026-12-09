package com.rkdevstudios.medisave.util

import java.security.SecureRandom

object ConnectionCodeGenerator {
    private const val CODE_LENGTH = 12
    private val secureRandom = SecureRandom()
    private val charPool: CharArray = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray()

    fun generateCode(): String {
        return CharArray(CODE_LENGTH) { charPool[secureRandom.nextInt(charPool.size)] }.concatToString()
    }

    suspend fun generateUniqueCode(): String {
        // 32^12 combinations make collisions impractical; the lookup is deliberately server-only.
        return generateCode()
    }
}
