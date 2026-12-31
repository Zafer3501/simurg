package com.simurg.asistani.core

import android.content.Context
import com.simurg.asistani.alarms.AlarmScheduler
import com.simurg.asistani.alarms.AndroidAlarmSetter
import com.simurg.asistani.data.DailyTaskActions
import com.simurg.asistani.data.DailyTaskStore
import com.simurg.asistani.data.DbHelper
import com.simurg.asistani.modules.aiupdate.AiReleaseChecker
import com.simurg.asistani.modules.aiupdate.AiUpdateStore
import com.simurg.asistani.modules.aiupdate.KeystoreTokenStore
import com.simurg.asistani.modules.aiupdate.TokenStore
import com.simurg.asistani.modules.cargo.CargoRuleStore
import com.simurg.asistani.modules.device.DeviceStatusReader
import com.simurg.asistani.modules.notes.NoteStore
import com.simurg.asistani.modules.notes.SnippetStore
import com.simurg.asistani.modules.quake.EarthquakeFeed
import com.simurg.asistani.modules.quake.QuakeSentStore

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

    val httpFetcher: HttpFetcher = DefaultHttpFetcher()
    val tokenStore: TokenStore = KeystoreTokenStore(context)

    val dbHelper = DbHelper(context)
    val dailyTaskStore = DailyTaskStore(dbHelper.writableDatabase)
    val dailyTaskActions = DailyTaskActions(
        dailyTaskStore,
        AlarmScheduler({ gate.isGranted(SimurgPermission.SCHEDULE_EXACT_ALARM) }, AndroidAlarmSetter(context))
    )
    val noteStore = NoteStore(dbHelper.writableDatabase)
    val snippetStore = SnippetStore(dbHelper.writableDatabase)
    val cargoRuleStore = CargoRuleStore(dbHelper.writableDatabase)
    val quakeSentStore = QuakeSentStore(dbHelper.writableDatabase)
    val aiUpdateStore = AiUpdateStore(dbHelper.writableDatabase)

    val earthquakeFeed = EarthquakeFeed(
        fetcher = httpFetcher,
        primaryUrl = EarthquakeFeed.PRIMARY_URL,
        fallbackUrl = EarthquakeFeed.FALLBACK_URL
    )
    val aiReleaseChecker = AiReleaseChecker(httpFetcher)
    val deviceStatusReader = DeviceStatusReader(context)
}
