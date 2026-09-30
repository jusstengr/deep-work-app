package com.deepwork.app.platform.apps

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.telecom.TelecomManager
import android.view.inputmethod.InputMethodManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SystemPackageExclusions
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        @Volatile
        private var excludedPackages: Set<String> = baseExcludedPackages + context.packageName

        fun refresh(): Set<String> {
            excludedPackages =
                buildSet {
                    addAll(baseExcludedPackages)
                    add(context.packageName)
                    addAll(defaultLauncherPackages())
                    addAll(enabledKeyboardPackages())
                    defaultDialerPackage()?.let(::add)
                    addAll(dialerPackages())
                }
            return excludedPackages
        }

        fun isExcluded(packageName: String): Boolean = packageName in excludedPackages

        private fun defaultLauncherPackages(): Set<String> {
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            return context.packageManager
                .queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
                .mapNotNull { resolveInfo -> resolveInfo.activityInfo?.packageName }
                .toSet()
        }

        private fun enabledKeyboardPackages(): Set<String> =
            context
                .getSystemService(InputMethodManager::class.java)
                ?.enabledInputMethodList
                ?.mapTo(linkedSetOf()) { inputMethod -> inputMethod.packageName }
                .orEmpty()

        private fun defaultDialerPackage(): String? =
            context
                .getSystemService(TelecomManager::class.java)
                ?.defaultDialerPackage

        private fun dialerPackages(): Set<String> =
            context.packageManager
                .queryIntentActivities(Intent(Intent.ACTION_DIAL), PackageManager.MATCH_DEFAULT_ONLY)
                .mapNotNull { resolveInfo -> resolveInfo.activityInfo?.packageName }
                .toSet()

        private companion object {
            val baseExcludedPackages =
                setOf(
                    "com.android.settings",
                    "com.android.systemui",
                    "com.android.dialer",
                    "com.android.phone",
                    "com.android.server.telecom",
                    "com.android.emergency",
                    "com.google.android.dialer",
                    "com.google.android.emergency",
                )
        }
    }
