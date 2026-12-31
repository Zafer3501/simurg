package com.simurg.asistani.workers

import com.simurg.asistani.modules.aiupdate.AiReleaseChecker
import com.simurg.asistani.modules.aiupdate.ReleaseInfo
import com.simurg.asistani.modules.quake.Earthquake
import com.simurg.asistani.modules.quake.EarthquakeNotifier
import com.simurg.asistani.modules.quake.QuakeSentStore

data class SyncSummary(
    val newQuakes: List<Earthquake>,
    val updatedReleases: List<ReleaseInfo>
)

/** Pure-JVM sync coordinator used by SimurgSyncWorker and unit tests. */
class SimurgSyncRunner(
    private val fetchQuakes: () -> List<Earthquake>,
    private val wasQuakeSent: (key: String, nowMillis: Long, windowMillis: Long) -> Boolean,
    private val markQuakeSent: (key: String, sentAtMillis: Long) -> Unit,
    private val fetchLatestRelease: (repo: String, token: String?) -> Result<ReleaseInfo>,
    private val getSavedVersion: (repo: String) -> String?,
    private val saveVersion: (repo: String, version: String) -> Unit,
    private val getGithubToken: () -> String? = { null },
    private val nowMillis: () -> Long = { System.currentTimeMillis() },
    private val repos: List<String> = DEFAULT_REPOS,
    private val threshold: Double = EarthquakeNotifier.DEFAULT_THRESHOLD
) {
    fun runOnce(): SyncSummary {
        val now = nowMillis()
        val newQuakes = mutableListOf<Earthquake>()
        val candidates = EarthquakeNotifier.thresholdMet(fetchQuakes(), threshold)
        for (quake in candidates) {
            val key = QuakeSentStore.keyOf(quake)
            if (!wasQuakeSent(key, now, QuakeSentStore.WINDOW_MS)) {
                markQuakeSent(key, now)
                newQuakes += quake
            }
        }

        val token = getGithubToken()?.takeIf { it.isNotBlank() }
        val updatedReleases = mutableListOf<ReleaseInfo>()
        for (repo in repos) {
            val latest = fetchLatestRelease(repo, token).getOrNull() ?: continue
            val previous = getSavedVersion(repo)
            if (previous != latest.tagName) {
                saveVersion(repo, latest.tagName)
                updatedReleases += latest
            }
        }

        return SyncSummary(newQuakes = newQuakes, updatedReleases = updatedReleases)
    }

    companion object {
        val DEFAULT_REPOS: List<String> = listOf(
            "anthropics/claude-code",
            "sst/opencode",
            "google-gemini/gemini-cli"
        )

        fun fromChecker(
            fetchQuakes: () -> List<Earthquake>,
            wasQuakeSent: (String, Long, Long) -> Boolean,
            markQuakeSent: (String, Long) -> Unit,
            checker: AiReleaseChecker,
            getSavedVersion: (String) -> String?,
            saveVersion: (String, String) -> Unit,
            getGithubToken: () -> String?
        ): SimurgSyncRunner = SimurgSyncRunner(
            fetchQuakes = fetchQuakes,
            wasQuakeSent = wasQuakeSent,
            markQuakeSent = markQuakeSent,
            fetchLatestRelease = { repo, token -> checker.latest(repo, token) },
            getSavedVersion = getSavedVersion,
            saveVersion = saveVersion,
            getGithubToken = getGithubToken
        )
    }
}
