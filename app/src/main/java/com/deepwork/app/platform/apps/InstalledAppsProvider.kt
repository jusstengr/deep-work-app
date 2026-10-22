package com.deepwork.app.platform.apps

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.deepwork.app.domain.model.InstalledApp
import com.deepwork.app.domain.repository.InstalledAppRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InstalledAppsProvider
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val systemPackageExclusions: SystemPackageExclusions,
    ) : InstalledAppRepository {
        override suspend fun getInstalledApps(): List<InstalledApp> =
            withContext(Dispatchers.Default) {
                systemPackageExclusions.refresh()
                val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

                context.packageManager
                    .queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
                    .asSequence()
                    .mapNotNull { resolveInfo ->
                        val activityInfo = resolveInfo.activityInfo ?: return@mapNotNull null
                        val packageName = activityInfo.packageName
                        if (systemPackageExclusions.isExcluded(packageName)) {
                            return@mapNotNull null
                        }

                        InstalledApp(
                            packageName = packageName,
                            label = resolveInfo.loadLabel(context.packageManager).toString(),
                        )
                    }.distinctBy(InstalledApp::packageName)
                    .sortedBy(InstalledApp::label)
                    .toList()
            }
    }
