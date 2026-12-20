package com.simurg.asistani.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.webkit.JavascriptInterface
import com.simurg.asistani.core.ModuleRegistry
import com.simurg.asistani.core.PermissionGate
import com.simurg.asistani.core.SimurgPermission
import com.simurg.asistani.data.DailyTaskActions
import com.simurg.asistani.data.DailyTaskStore

object WebViewAllowlist {
    private val ALLOWED = setOf(
        "getStatus", "listModules", "openPermissionSettings",
        "listDailyTasks", "addDailyTask", "completeDailyTask",
        "getTranslationStatus", "copyCommandForTermux", "openTermuxWithCommand",
        "getAppName", "runCommand",
        "listNotes", "addNote", "deleteNote", "listSnippets", "addSnippet", "deleteSnippet"
    )

    fun isAllowed(method: String): Boolean = method in ALLOWED
}

class WebViewBridge(
    private val gate: PermissionGate,
    private val registry: ModuleRegistry,
    private val context: Context? = null,
    private val dailyTaskStore: DailyTaskStore? = null,
    private val dailyTaskActions: DailyTaskActions? = null,
    private val noteStore: com.simurg.asistani.modules.notes.NoteStore? = null,
    private val snippetStore: com.simurg.asistani.modules.notes.SnippetStore? = null
) {
    @JavascriptInterface
    fun getStatus(): String {
        val permissions = SimurgPermission.entries.joinToString(",") { permission ->
            "{\"name\":\"${permission.name}\",\"granted\":${gate.isGranted(permission)}}"
        }
        return "{\"permissions\":[$permissions],\"modules\":${registry.all().size}}"
    }

    @JavascriptInterface
    fun listModules(): String = "{\"modules\":${registry.all().size}}"

    @JavascriptInterface
    fun openPermissionSettings(name: String): String {
        val permission = runCatching { SimurgPermission.valueOf(name) }.getOrNull()
            ?: return "unknown"
        val context = context ?: return permission.name

        val intent = when (permission) {
            SimurgPermission.NOTIFICATION_LISTENER ->
                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            SimurgPermission.SCHEDULE_EXACT_ALARM ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                } else {
                    appDetailsIntent(context)
                }
            else -> appDetailsIntent(context)
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
        return permission.name
    }

    @JavascriptInterface
    fun listDailyTasks(): String {
        val store = dailyTaskStore ?: return "{\"error\":\"not_configured\"}"
        val json = store.all().joinToString(",") { task ->
            "{\"id\":${task.id},\"title\":\"${jsonEscape(task.title)}\",\"dueAtMillis\":${task.dueAtMillis},\"done\":${task.done}}"
        }
        return "{\"tasks\":[$json]}"
    }

    @JavascriptInterface
    fun addDailyTask(title: String, dueAtMillis: Long): String {
        val actions = dailyTaskActions ?: return "{\"error\":\"not_configured\"}"
        return if (actions.add(title, dueAtMillis).isSuccess) "{\"ok\":true}" else "{\"ok\":false}"

    }

    @JavascriptInterface
    fun completeDailyTask(id: Long): String {
        val actions = dailyTaskActions ?: return "{\"error\":\"not_configured\"}"
        return if (actions.complete(id).isSuccess) "{\"ok\":true}" else "{\"ok\":false}"

    }

    @JavascriptInterface
    fun getTranslationStatus(): String {
        // No endpoint/key configured by default; never store secrets in config.
        val configured = com.simurg.asistani.modules.translation.TranslationSetupCheck.isConfigured("", "")
        val status = if (configured) "configured" else "setup_required"
        return "{\"status\":\"$status\"}"
    }

    @JavascriptInterface
    fun copyCommandForTermux(command: String): String {
        val ctx = context ?: return "{\"ok\":false,\"reason\":\"no_context\"}"
        val clipboard = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
            ?: return "{\"ok\":false,\"reason\":\"no_clipboard\"}"
        val result = com.simurg.asistani.runner.ClipboardCommandRunner { text ->
            val clip = android.content.ClipData.newPlainText("simurg-command", text)
            clipboard.setPrimaryClip(clip)
        }.run(command)
        return "{\"ok\":${result.ok},\"reason\":${jsonString(result.reason)}}"
    }

    @JavascriptInterface
    fun getAppName(): String {
        val flavor = com.simurg.asistani.BuildConfig.FLAVOR
        val name = if (flavor == "b") "Simurg B" else "Simurg"
        return "{\"name\":\"$name\",\"flavor\":\"$flavor\"}"
    }

    @JavascriptInterface
    fun runCommand(command: String): String {
        val ctx = context ?: return "{\"ok\":false,\"reason\":\"no_context\"}"
        if (com.simurg.asistani.BuildConfig.FLAVOR != "b") {
            return "{\"ok\":false,\"reason\":\"safe_flavor\"}"
        }
        val result = runCatching {
            val runnerClass = Class.forName("com.simurg.asistani.command.TermuxCommandRunner")
            val runner = runnerClass.getDeclaredConstructor().newInstance() as com.simurg.asistani.runner.CommandRunner
            runner.run(command)
        }.getOrNull() ?: return "{\"ok\":false,\"reason\":\"runner_unavailable\"}"
        return "{\"ok\":${result.ok},\"output\":\"${jsonEscape(result.output)}\",\"reason\":${jsonString(result.reason)}}"
    }

    @JavascriptInterface
    fun listNotes(): String {
        val store = noteStore ?: return "{\"error\":\"not_configured\"}"
        val json = store.all().joinToString(",") { note ->
            "{\"id\":${note.id},\"title\":\"${jsonEscape(note.title)}\",\"body\":\"${jsonEscape(note.body)}\",\"updatedAt\":${note.updatedAt}}"
        }
        return "{\"notes\":[$json]}"
    }

    @JavascriptInterface
    fun addNote(title: String, body: String): String {
        val store = noteStore ?: return "{\"error\":\"not_configured\"}"
        return if (store.insert(title, body) > 0) "{\"ok\":true}" else "{\"ok\":false}"
    }

    @JavascriptInterface
    fun deleteNote(id: Long): String {
        val store = noteStore ?: return "{\"error\":\"not_configured\"}"
        return "{\"ok\":${store.delete(id)}}"
    }

    @JavascriptInterface
    fun listSnippets(): String {
        val store = snippetStore ?: return "{\"error\":\"not_configured\"}"
        val json = store.all().joinToString(",") { s ->
            "{\"id\":${s.id},\"name\":\"${jsonEscape(s.name)}\",\"code\":\"${jsonEscape(s.code)}\",\"language\":\"${jsonEscape(s.language)}\"}"
        }
        return "{\"snippets\":[$json]}"
    }

    @JavascriptInterface
    fun addSnippet(name: String, code: String, language: String): String {
        val store = snippetStore ?: return "{\"error\":\"not_configured\"}"
        return if (store.insert(name, code, language) > 0) "{\"ok\":true}" else "{\"ok\":false}"
    }

    @JavascriptInterface
    fun deleteSnippet(id: Long): String {
        val store = snippetStore ?: return "{\"error\":\"not_configured\"}"
        return "{\"ok\":${store.delete(id)}}"
    }

    @JavascriptInterface
    fun openTermuxWithCommand(command: String): String {
        val ctx = context ?: return "{\"ok\":false,\"reason\":\"no_context\"}"
        val opened = com.simurg.asistani.runner.TermuxIntentOpener(ctx).openTermux(command)
        return "{\"ok\":$opened}"
    }

    private fun jsonString(value: String?): String =
        if (value == null) "null" else "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

    private fun appDetailsIntent(context: Context): Intent =
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:${context.packageName}")
        )

    private fun jsonEscape(value: String): String =
        value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")
}
