package com.simurg.asistani.core

import android.content.Context
import com.simurg.asistani.alarms.AndroidAlarmSetter
import com.simurg.asistani.alarms.AlarmScheduler
import com.simurg.asistani.data.DailyTaskActions
import com.simurg.asistani.data.DailyTaskStore
import com.simurg.asistani.data.DbHelper

class AppGraph(
    context: Context,
    signer: ModuleSigner,
    publicKeyEncoded: String
) {
    val modules: List<ModuleManifest> = LocalModuleCatalog.manifests(signer)

    val registry: ModuleRegistry = ModuleRegistry(ModuleManifestVerifier(), publicKeyEncoded)
        .also { reg -> modules.forEach { reg.register(it).getOrThrow() } }

    val gate: PermissionGate = PermissionGate { permission ->
        PermissionChecker.isGranted(context, permission)
    }

    val dbHelper = DbHelper(context)
    val dailyTaskStore = DailyTaskStore(dbHelper.writableDatabase)
    val dailyTaskActions = DailyTaskActions(
        dailyTaskStore,
        AlarmScheduler({ gate.isGranted(SimurgPermission.SCHEDULE_EXACT_ALARM) }, AndroidAlarmSetter(context))
    )
    val noteStore = com.simurg.asistani.modules.notes.NoteStore(dbHelper.writableDatabase)
    val snippetStore = com.simurg.asistani.modules.notes.SnippetStore(dbHelper.writableDatabase)
}
