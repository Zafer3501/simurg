package com.simurg.asistani.workers

import com.simurg.asistani.modules.aiupdate.ReleaseInfo
import com.simurg.asistani.modules.quake.Earthquake
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SimurgSyncRunnerTest {
    @Test
    fun filtersQuakesByThresholdAndDeduplicates() {
        val sent = mutableSetOf<String>()
        val small = Earthquake(3.2, "Small", 1000L)
        val big = Earthquake(4.7, "Big", 2000L)
        val runner = SimurgSyncRunner(
            fetchQuakes = { listOf(small, big) },
            wasQuakeSent = { key, _, _ -> key in sent },
            markQuakeSent = { key, _ -> sent += key },
            fetchLatestRelease = { _, _ -> Result.failure(IllegalStateException("offline")) },
            getSavedVersion = { null },
            saveVersion = { _, _ -> },
            nowMillis = { 5000L },
            repos = emptyList()
        )

        val first = runner.runOnce()
        val second = runner.runOnce()

        assertEquals(listOf(big), first.newQuakes)
        assertTrue(second.newQuakes.isEmpty())
    }

    @Test
    fun savesOnlyNewAiReleaseVersionsAndPassesToken() {
        val saved = mutableMapOf("repo/a" to "v1.0.0")
        var receivedToken: String? = null
        val runner = SimurgSyncRunner(
            fetchQuakes = { emptyList() },
            wasQuakeSent = { _, _, _ -> false },
            markQuakeSent = { _, _ -> },
            fetchLatestRelease = { repo, token ->
                receivedToken = token
                val tag = if (repo == "repo/a") "v1.0.0" else "v2.1.0"
                Result.success(ReleaseInfo(repo, tag, "2026-12-27"))
            },
            getSavedVersion = { saved[it] },
            saveVersion = { repo, ver -> saved[repo] = ver },
            getGithubToken = { "secret-token" },
            repos = listOf("repo/a", "repo/b")
        )

        val summary = runner.runOnce()

        assertEquals("secret-token", receivedToken)
        assertEquals(listOf("repo/b"), summary.updatedReleases.map { it.repo })
        assertEquals("v2.1.0", saved["repo/b"])
    }
}
