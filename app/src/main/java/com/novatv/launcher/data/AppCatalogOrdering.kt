package com.novatv.launcher.data

/** Returns installed apps in the requested package order, skipping missing and repeated packages. */
internal fun orderAppsByPackagePriority(
    installedApps: List<TvApp>,
    preferredPackages: List<String>
): List<TvApp> {
    val byPackage = installedApps.associateBy { it.packageName }
    return preferredPackages.distinct().mapNotNull { packageName -> byPackage[packageName] }
}
