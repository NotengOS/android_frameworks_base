/*
 * Copyright (C) 2024 The Nothing Project
 *
 * Ported from stock NothingOS SystemUI decompilation.
 */
package com.nothing.sdk.features

object NtFeaturesUtils {
    @JvmStatic
    fun isSupport(featureName: String): Boolean {
        try {
            val cls = Class.forName("com.nothing.NtFeaturesUtils")
            val field = cls.getDeclaredField(featureName).apply { isAccessible = true }
            val featureId = field.getInt(null)
            val method = cls.getDeclaredMethod("isSupport", IntArray::class.java).apply {
                isAccessible = true
            }
            return (method.invoke(null, intArrayOf(featureId)) as? Boolean) ?: false
        } catch (_: Throwable) {
            return false
        }
    }
}
