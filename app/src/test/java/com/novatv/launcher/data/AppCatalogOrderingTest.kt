package com.novatv.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Test

class AppCatalogOrderingTest {
    @Test
    fun preferredAppsFollowConfiguredOrderAndMissingPackagesAreSkipped() {
        val installed = listOf(
            TvApp(name = "YouTube", packageName = "com.google.android.youtube.tv", icon = null),
            TvApp(name = "Netflix", packageName = "com.netflix.ninja", icon = null),
            TvApp(name = "Plex", packageName = "tv.plex.client", icon = null)
        )

        val actual = orderAppsByPackagePriority(
            installedApps = installed,
            preferredPackages = listOf(
                "com.netflix.ninja",
                "missing.package",
                "com.google.android.youtube.tv"
            )
        )

        assertEquals(listOf("Netflix", "YouTube"), actual.map { it.name })
    }

    @Test
    fun duplicatePreferredPackagesDoNotDuplicateCards() {
        val installed = listOf(
            TvApp(name = "Netflix", packageName = "com.netflix.ninja", icon = null)
        )

        val actual = orderAppsByPackagePriority(
            installedApps = installed,
            preferredPackages = listOf("com.netflix.ninja", "com.netflix.ninja")
        )

        assertEquals(1, actual.size)
        assertEquals("Netflix", actual.single().name)
    }
}
