package com.prasheel.wakeupqralarm.qr

import android.content.Context

object QrStorage {

    private const val PREFS = "qr_prefs"
    private const val KEY_QRS = "saved_qrs"

    fun saveQr(
        context: Context,
        qrValue: String
    ) {

        val prefs =
            context.getSharedPreferences(
                PREFS,
                Context.MODE_PRIVATE
            )

        val currentQrs =
            prefs.getStringSet(
                KEY_QRS,
                mutableSetOf()
            )?.toMutableSet()
                ?: mutableSetOf()

        currentQrs.add(qrValue)

        prefs.edit()
            .putStringSet(
                KEY_QRS,
                currentQrs
            )
            .apply()
    }

    fun getQrs(
        context: Context
    ): List<String> {

        return context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )
            .getStringSet(
                KEY_QRS,
                emptySet()
            )
            ?.toList()
            ?: emptyList()
    }

    fun deleteQr(
        context: Context,
        qrValue: String
    ) {

        val prefs =
            context.getSharedPreferences(
                PREFS,
                Context.MODE_PRIVATE
            )

        val currentQrs =
            prefs.getStringSet(
                KEY_QRS,
                mutableSetOf()
            )?.toMutableSet()
                ?: mutableSetOf()

        currentQrs.remove(qrValue)

        prefs.edit()
            .putStringSet(
                KEY_QRS,
                currentQrs
            )
            .apply()
    }
}