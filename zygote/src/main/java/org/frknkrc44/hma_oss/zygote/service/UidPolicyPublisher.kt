package org.frknkrc44.hma_oss.zygote.service

import android.content.pm.ApplicationInfo
import android.os.Process
import android.os.SystemProperties
import android.system.Os
import org.frknkrc44.hma_oss.zygote.util.ServiceUtils.binderLocalScope
import icu.nullptr.hidemyapplist.common.Constants
import icu.nullptr.hidemyapplist.common.Utils.getInstalledApplicationsCompat
import icu.nullptr.hidemyapplist.common.Utils.isSystemApp
import icu.nullptr.hidemyapplist.common.JsonConfig
import org.frknkrc44.hma_oss.common.BuildConfig
import org.frknkrc44.hma_oss.zygote.util.Logcat.logE
import org.frknkrc44.hma_oss.zygote.util.Logcat.logI
import org.frknkrc44.hma_oss.zygote.util.UserManagerUtils
import org.frknkrc44.hma_oss.zygote.util.ActivityManagerUtils
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit

/** Publishes bounded, per-caller snapshots. No UID syscall runs in system_server. */
class UidPolicyPublisher(
    private val service: HMAService,
    private val root: File,
    private val executor: ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor { job ->
        Thread(job, "HMA-UidRules").apply { isDaemon = true }
    },
) {
    private val schedulingLock = Any()
    private val completionLock = Object()
    private var requestVersion = 0L
    private var completedVersion = 0L
    private var scheduled: ScheduledFuture<*>? = null
    private val retryDelaysMs = longArrayOf(1000, 3000, 10000)
    private val publicationLock = Any()
    @Volatile var status = "PENDING"
        private set
    @Volatile private var eligiblePackages: Set<String> = emptySet()
    @Volatile private var diagnosticsByPackage: Map<String, String> = emptyMap()
    val eligiblePackageSet: Set<String> get() = eligiblePackages
    fun getEligiblePackages(): Array<String> = eligiblePackages.toTypedArray()
    /**
     * Packages (and their users) covered by the last published rules. It is intentionally kept
     * after disabling or a failed publication so running filtered processes can still be
     * restarted by [restartTargets].
     */
    @Volatile private var affected: Set<Pair<String, Int>> = emptySet()
    @Volatile private var activeGeneration: String? = null
    @Volatile private var publishedSignature: String? = null
    private var forceNext = false
    private val excluded = setOf(BuildConfig.APP_PACKAGE_NAME, "com.sukisu.ultra",
        "me.weishu.kernelsu", "me.bmax.apatch", "com.topjohnwu.magisk")

    private fun markVersionFinished(version: Long) {
        val isLatest = synchronized(schedulingLock) { version == requestVersion }
        if (!isLatest) return
        synchronized(completionLock) {
            if (version > completedVersion) completedVersion = version
            completionLock.notifyAll()
        }
    }

    fun schedule(force: Boolean = false) = synchronized(schedulingLock) {
        if (force) forceNext = true
        val version = ++requestVersion
        scheduled?.cancel(false)
        status = "PENDING"
        scheduled = executor.schedule(Runnable { publishWhenReady(version, 0) }, 0, TimeUnit.MILLISECONDS)
    }

    private fun defer(version: Long, failures: Int, delayMs: Long, nextStatus: String) =
        synchronized(schedulingLock) {
            if (version == requestVersion) {
                status = nextStatus
                scheduled = executor.schedule(
                    Runnable { publishWhenReady(version, failures) }, delayMs, TimeUnit.MILLISECONDS)
            }
        }

    private fun publishWhenReady(version: Long, failures: Int) {
        if (synchronized(schedulingLock) { version != requestVersion }) return
        val workMode = service.getManagerWorkMode()
        if (workMode == Constants.MANAGER_WORK_MODE_LOADING ||
            workMode == Constants.MANAGER_WORK_MODE_UNKNOWN) {
            // Presets and hooks are still being initialized during system_server startup.
            // Do not publish partial rules; retry until the service finishes loading.
            defer(version, failures, 1000, "PENDING")
            return
        }
        val config = service.getConfig()
        val enabled = config.uidFilterEnabled && config.uidFilterRevision == 3
        val signature = if (enabled) inputSignature(config) else null
        val forced = synchronized(schedulingLock) {
            val value = forceNext
            forceNext = false
            value
        }
        if (!forced && signature != null && signature == publishedSignature && status.startsWith("READY ")) {
            // UID-related configuration did not change; keep the already published rules.
            logI(TAG) { "UID rules unchanged, skip republishing" }
            markVersionFinished(version)
            return
        }
        if (enabled && !SystemProperties.getBoolean("sys.boot_completed", false)) {
            // Settings/WebView providers are not available during early system_server startup.
            // Wait on our own worker; never delay a system boot thread or publish a partial list.
            defer(version, failures, 1000, "WAITING_BOOT")
            markVersionFinished(version)
            return
        }
        val ok = publish(version)
        if (!ok && failures < retryDelaysMs.size) {
            defer(version, failures + 1, retryDelaysMs[failures],
                "RETRYING ${failures + 1}/${retryDelaysMs.size}: $status")
        }
        markVersionFinished(version)
    }

    fun disableImmediately(version: Long? = null) = synchronized(publicationLock) {
        root.mkdirs()
        atomicWrite(File(root, "active"), "OFF\n")
        eligiblePackages = emptySet()
        diagnosticsByPackage = emptyMap()
        // Keep 'affected' so processes started with the previous rules can still be restarted.
        status = "OFF"
        publishedSignature = null
        activeGeneration = null
        synchronized(schedulingLock) { forceNext = false }
        pruneGenerations(emptySet())
        if (version != null) markVersionFinished(version)
    }

    fun restartTargets(): Int {
        val targets = affected.toList()
        var count = 0
        for ((name, user) in targets) {
            if (name in excluded) continue
            runCatching { binderLocalScope { ActivityManagerUtils.forceStopPackage(name, user) }; count++ }
        }
        logI(TAG) { "Restarted $count UID filter target(s) out of ${targets.size}" }
        return count
    }

    fun diagnosePackage(packageName: String, waitTimeoutMs: Long = 5000L): String {
        val workMode = service.getManagerWorkMode()
        if (workMode != Constants.MANAGER_WORK_MODE_OK) {
            if (workMode == Constants.MANAGER_WORK_MODE_LOADING ||
                workMode == Constants.MANAGER_WORK_MODE_UNKNOWN) {
                return "BACKEND_NOT_READY"
            }
            return "PUBLISHER_ERROR:Manager work mode $workMode"
        }
        val deadline = System.currentTimeMillis() + waitTimeoutMs
        synchronized(completionLock) {
            while (completedVersion < synchronized(schedulingLock) { requestVersion }) {
                val remaining = deadline - System.currentTimeMillis()
                if (remaining <= 0L) break
                runCatching { completionLock.wait(remaining) }
            }
        }
        val targetVersion = synchronized(schedulingLock) { requestVersion }
        val snapshot = service.getConfig()
        val currentStatus = status
        if (!snapshot.uidFilterEnabled || snapshot.uidFilterRevision != 3) return "GLOBAL_DISABLED"
        if (currentStatus == "WAITING_BOOT") return "WAITING_BOOT"
        if (currentStatus.startsWith("ERROR")) {
            return "PUBLISHER_ERROR:" + currentStatus.removePrefix("ERROR ").trim()
        }
        if (packageName !in snapshot.scope) return "HIDE_DISABLED"
        if (packageName in eligiblePackages) return "ACTIVE"
        if (snapshot.scope[packageName]?.uidFilterForApp != true) return "APP_DISABLED"
        diagnosticsByPackage[packageName]?.let { return it }
        if (packageName in excluded) return "EXCLUDED_APP"
        return if (synchronized(completionLock) { completedVersion < targetVersion }) {
            "PUBLISHER_PENDING"
        } else {
            "INVALID_UID"
        }
    }

    private fun reasonPriority(reason: String): Int = when {
        reason == "ACTIVE" -> 100
        reason.startsWith("OVER_UID_LIMIT:") -> 90
        reason == "NO_HIDDEN_TARGETS" -> 80
        reason == "SHARED_UID_OPT_OUT" -> 70
        reason == "SHARED_UID_SYSTEM" -> 60
        reason == "SYSTEM_APP" -> 50
        reason == "EXCLUDED_APP" -> 40
        reason == "APP_DISABLED" -> 30
        reason == "INVALID_UID" -> 20
        else -> 10
    }

    private fun recordPackageDiagnostic(
        diagnostics: MutableMap<String, String>,
        packageName: String,
        reason: String,
    ) {
        val current = diagnostics[packageName]
        if (current == null || reasonPriority(reason) > reasonPriority(current)) {
            diagnostics[packageName] = reason
        }
    }

    private fun publish(version: Long = 0L): Boolean {
        val startedAt = System.nanoTime()
        try {
            root.mkdirs()
            Os.chmod(root.path, 0x1ed) // 0755, owned by system; no app write access.
            val snapshot = service.getConfig()
            if (!snapshot.uidFilterEnabled || snapshot.uidFilterRevision != 3) {
                disableImmediately(version)
                return true
            }
            val generation = "g${Process.myPid()}_${System.nanoTime()}"
            val directory = File(root, generation).apply { mkdirs() }
            Os.chmod(directory.path, 0x1ed)
            var callers = 0
            val publishedPackages = mutableSetOf<String>()
            val newAffected = mutableSetOf<Pair<String, Int>>()
            val diagnostics = mutableMapOf<String, String>()
            binderLocalScope {
                for (user in UserManagerUtils.userIds) {
                    val apps = service.pms.getInstalledApplicationsCompat(0L, user)
                    // Record out-of-range / system scoped apps first for accurate diagnostics.
                    for (app in apps) {
                        val pkg = app.packageName
                        if (pkg !in snapshot.scope) continue
                        if (app.uid % 100000 !in 10000..19999) {
                            val r = when {
                                pkg in excluded -> "EXCLUDED_APP"
                                app.isSystemApp() -> "SYSTEM_APP"
                                else -> "INVALID_UID"
                            }
                            recordPackageDiagnostic(diagnostics, pkg, r)
                        }
                    }
                    val byUid = apps.filter { it.uid % 100000 in 10000..19999 }
                        .groupBy { it.uid }
                    for ((uid, group) in byUid) {
                        val scopedInGroup = group.filter { it.packageName in snapshot.scope }
                        // A shared UID with a system/critical app is never targeted.
                        if (group.any { it.isSystemApp() || it.packageName in excluded }) {
                            for (app in scopedInGroup) {
                                val r = when {
                                    app.packageName in excluded -> "EXCLUDED_APP"
                                    app.isSystemApp() -> "SYSTEM_APP"
                                    group.any { it.isSystemApp() } -> "SHARED_UID_SYSTEM"
                                    else -> "EXCLUDED_APP"
                                }
                                recordPackageDiagnostic(diagnostics, app.packageName, r)
                            }
                            continue
                        }
                        val configured = scopedInGroup
                            .filter { snapshot.scope[it.packageName]?.uidFilterForApp == true }
                            .map { it.packageName }
                        if (configured.isEmpty()) {
                            scopedInGroup.forEach { recordPackageDiagnostic(diagnostics, it.packageName, "APP_DISABLED") }
                            continue
                        }
                        // Only block shared UID when another hiding-enabled sibling explicitly disabled UID filtering.
                        if (scopedInGroup.any { snapshot.scope[it.packageName]?.uidFilterForApp != true }) {
                            scopedInGroup.forEach { app ->
                                val r = if (snapshot.scope[app.packageName]?.uidFilterForApp == true) {
                                    "SHARED_UID_OPT_OUT"
                                } else {
                                    "APP_DISABLED"
                                }
                                recordPackageDiagnostic(diagnostics, app.packageName, r)
                            }
                            continue
                        }
                        val hidden = byUid.filter { (targetUid, targets) ->
                            targetUid != uid && targets.all { target ->
                                configured.any { caller -> service.shouldHide(caller, target.packageName) }
                            }
                        }.keys.sorted()
                        // Never truncate: partial hiding would silently change the policy.
                        if (hidden.isEmpty()) {
                            configured.forEach { recordPackageDiagnostic(diagnostics, it, "NO_HIDDEN_TARGETS") }
                            continue
                        }
                        configured.forEach {
                            newAffected.add(it to user)
                            publishedPackages.add(it)
                            recordPackageDiagnostic(diagnostics, it, "ACTIVE")
                        }
                        atomicWrite(File(directory, uid.toString()),
                            "HMA_UID_3\n${uid}\n" + hidden.joinToString("\n", postfix = "\n"))
                        callers++
                    }
                }
            }
            val pkgCount = publishedPackages.size
            // Config changes during computation leave the old snapshot active.
            atomicWrite(File(directory, "summary"), "callers=$callers\npackages=$pkgCount\nversion=${BuildConfig.APP_VERSION_NAME}\n")
            val bootId = File("/proc/sys/kernel/random/boot_id").readText().trim()
            synchronized(publicationLock) {
                if (service.getConfig() !== snapshot || (!snapshot.uidFilterEnabled || snapshot.uidFilterRevision != 3)) {
                    schedule()
                    return true
                }
                atomicWrite(File(root, "active"), "$bootId $generation\n")
                eligiblePackages = publishedPackages.toSet()
                diagnosticsByPackage = diagnostics.toMap()
                affected = newAffected.toSet()
                status = "READY $pkgCount"
                publishedSignature = inputSignature(snapshot)
                val previousGeneration = activeGeneration
                activeGeneration = generation
                pruneGenerations(setOfNotNull(generation, previousGeneration))
            }
            val elapsedMs = (System.nanoTime() - startedAt) / 1_000_000
            logI(TAG) { "Published UID rules: $pkgCount package(s), $callers caller(s), ${elapsedMs}ms" }
            return true
        } catch (cause: Throwable) {
            // Disable future installations on failure; an old allow/deny list is not substituted.
            runCatching { atomicWrite(File(root, "active"), "OFF\n") }
            eligiblePackages = emptySet()
            diagnosticsByPackage = emptyMap()
            // Keep 'affected' so processes started with the old rules can still be restarted.
            publishedSignature = null
            activeGeneration = null
            status = "ERROR ${cause.javaClass.simpleName}: ${cause.message.orEmpty().lineSequence().firstOrNull().orEmpty().take(160)}"
            logE(TAG, cause) { "UID policy publication failed; new processes stay unchanged" }
            return false
        }
    }

    /** Digest of the configuration fields that can change published UID rules. */
    private fun inputSignature(config: JsonConfig): String {
        val builder = StringBuilder()
        builder.append(config.uidFilterEnabled).append('|')
            .append(config.uidFilterRevision).append('|')
        config.scope.entries.sortedBy { it.key }.forEach { (pkg, app) ->
            builder.append(pkg).append('=')
                .append(app.uidFilterForApp).append(',')
                .append(app.useWhitelist).append(',')
                .append(app.excludeSystemApps).append(',')
                .append(app.extraAppList.joinToString(",")).append(',')
                .append(app.extraOppositeAppList.joinToString(",")).append(',')
                .append(app.applyTemplates.joinToString(",")).append(',')
                .append(app.applyPresets.joinToString(",")).append(';')
        }
        builder.append('|')
        config.templates.entries.sortedBy { it.key }.forEach { (name, template) ->
            builder.append(name).append('=').append(template.isWhitelist)
                .append(':').append(template.appList.joinToString(",")).append(';')
        }
        builder.append('|')
        config.ignoredPackagesForPresets.sorted().forEach { builder.append(it).append(',') }
        return sha256(builder.toString())
    }

    private fun sha256(text: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
        val out = StringBuilder(digest.size * 2)
        for (byte in digest) {
            val value = byte.toInt() and 0xff
            out.append("0123456789abcdef"[value shr 4])
            out.append("0123456789abcdef"[value and 0x0f])
        }
        return out.toString()
    }

    /** Remove obsolete generation directories, keeping the active one and the previous one. */
    private fun pruneGenerations(keep: Set<String>) {
        val children = root.listFiles() ?: return
        var removed = 0
        for (child in children) {
            if (!child.isDirectory) continue
            val name = child.name
            if (name in keep || !generationPattern.matches(name)) continue
            if (runCatching { child.deleteRecursively() }.getOrDefault(false)) removed++
        }
        if (removed > 0) logI(TAG) { "Pruned $removed obsolete UID rule generation(s)" }
    }

    private fun atomicWrite(file: File, text: String) {
        val next = File(file.parentFile, file.name + ".next")
        next.writeText(text, Charsets.UTF_8)
        Os.chmod(next.path, 0x1a4) // 0644
        Os.rename(next.path, file.path)
    }

    companion object {
        private const val TAG = "UidPolicy"
        private val generationPattern = Regex("g\\d+_\\d+")
    }
}
