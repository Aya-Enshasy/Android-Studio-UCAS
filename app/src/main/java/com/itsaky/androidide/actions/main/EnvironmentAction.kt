package com.itsaky.androidide.actions.main

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.itsaky.androidide.R
import com.itsaky.androidide.actions.ActionData
import com.itsaky.androidide.actions.ActionItem
import com.itsaky.androidide.activities.MainActivity
import com.itsaky.androidide.activities.PluginManagerActivity
import com.itsaky.androidide.idetooltips.TooltipTag
import com.itsaky.androidide.utils.Environment
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EnvironmentAction(context: Context, override val order: Int) : ActionItem {
    override val id = when (order) {
        6 -> "ucas.plugins"
        7 -> "ucas.sdk"
        else -> "ucas.environment"
    }
    override var label = context.getString(when (order) {
        6 -> R.string.ucas_plugins
        7 -> R.string.ucas_sdk
        else -> R.string.ucas_environment
    })
    override var icon = ContextCompat.getDrawable(context, R.drawable.ic_settings)
    override var visible = true
    override var enabled = true
    override var requiresUIThread = true
    override var location = ActionItem.Location.MAIN_SCREEN
    override fun retrieveTooltipTag(isReadOnlyContext: Boolean) = TooltipTag.MAIN_PREFERENCES

    override suspend fun execAction(data: ActionData): Boolean {
        val activity = data.get(Context::class.java) as? MainActivity ?: return false
        if (order == 6) {
            activity.startActivity(Intent(activity, PluginManagerActivity::class.java))
            return true
        }
        activity.lifecycleScope.launch {
            val report = withContext(Dispatchers.IO) { inspect(activity.applicationContext) }
            if (!activity.isFinishing && !activity.isDestroyed) {
                AlertDialog.Builder(activity).setTitle(label).setMessage(report)
                    .setPositiveButton(android.R.string.ok, null).show()
            }
        }
        return true
    }

    private fun inspect(storageContext: Context): String = buildString {
        appendLine("Local inventory • file presence only")
        appendLine()
        if (order == 7) {
            val sdk = Environment.ANDROID_HOME
            appendLine(sdk?.absolutePath ?: "SDK path unavailable")
            for (folder in listOf("platforms", "build-tools", "platform-tools", "cmdline-tools")) {
                appendLine()
                appendLine(folder)
                val dir = sdk?.let { File(it, folder) }
                val entries = dir?.listFiles()?.filter { it.isDirectory }?.map { it.name }?.sorted().orEmpty()
                appendLine(when {
                    dir?.isDirectory != true -> "Not found"
                    entries.isEmpty() -> "Directory present"
                    else -> entries.joinToString(", ")
                })
            }
        } else {
            appendLine("Free space: ${android.text.format.Formatter.formatFileSize(storageContext, storageContext.filesDir.usableSpace)}")
            appendLine("ABIs: ${android.os.Build.SUPPORTED_ABIS.joinToString()}")
            appendLine()
            val paths = listOf(
                "Java" to Environment.JAVA, "Android SDK" to Environment.ANDROID_HOME,
                "AAPT2" to Environment.AAPT2, "Gradle distributions" to Environment.GRADLE_DISTS,
                "Local Maven" to Environment.LOCAL_MAVEN_DIR, "Shell" to Environment.BASH_SHELL,
                "Templates" to Environment.TEMPLATES_DIR, "Optional NDK" to Environment.NDK_DIR,
            )
            for ((title, file) in paths) {
                val status = when {
                    file == null || !file.exists() -> "Not found"
                    file.isDirectory && file.list().isNullOrEmpty() -> "Empty or unreadable"
                    else -> "Present"
                }
                appendLine("$title • $status")
            }
        }
    }
}
