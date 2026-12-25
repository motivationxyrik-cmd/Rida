package com.example.core

import android.content.Context
import android.content.Intent
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.example.MainActivity
import com.example.R

object HomeScreenShortcutHelper {

    fun isPinSupported(context: Context): Boolean =
        ShortcutManagerCompat.isRequestPinShortcutSupported(context)

    fun pinToHomeScreen(
        context: Context,
        shortcutId: String = "teflpath_home",
        label: String = "TEFLPath",
        openTab: String = "jobs"
    ): Result<String> = runCatching {
        if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
            error("Your device launcher does not support pinned shortcuts.")
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_tab", openTab)
        }

        val shortcut = ShortcutInfoCompat.Builder(context, shortcutId)
            .setShortLabel(label)
            .setLongLabel("Open $label")
            .setIcon(IconCompat.createWithResource(context, R.mipmap.ic_launcher_round))
            .setIntent(launchIntent)
            .build()

        val requested = ShortcutManagerCompat.requestPinShortcut(context, shortcut, null)
        if (!requested) {
            error("Could not request home screen shortcut on this launcher.")
        }
        "Follow the launcher prompt to place $label on your home screen."
    }
}
