package com.example.data.service

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.example.domain.model.LauncherAppearancePreset

/**
 * Applies predefined Android launcher <activity-alias> selections via PackageManager.
 *
 * Subject to Android platform behavior: changing enabled launcher aliases may briefly
 * refresh or close the launcher task while the system launcher updates the home-screen shortcut.
 */
class LauncherAppearanceManager(
    private val context: Context
) {
    fun applyPreset(preset: LauncherAppearancePreset) {
        val pm = context.packageManager
        val pkg = context.packageName
        LauncherAppearancePreset.entries.forEach { entry ->
            val component = ComponentName(pkg, entry.aliasClassName)
            val targetState = if (entry == preset) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            runCatching {
                pm.setComponentEnabledSetting(
                    component,
                    targetState,
                    PackageManager.DONT_KILL_APP
                )
            }
        }
    }
}
