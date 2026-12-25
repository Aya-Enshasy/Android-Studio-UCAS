package com.itsaky.androidide.app

import android.content.Context
import com.itsaky.androidide.repositories.PluginRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.slf4j.LoggerFactory
import java.io.File

internal object BundledUcasAddons {
	private const val ASSET_DIR = "ucas-addons"
	private val logger = LoggerFactory.getLogger(BundledUcasAddons::class.java)
	private val installationMutex = Mutex()
	private val addons =
		mapOf(
			"layout-editor.cgp" to "org.appdevforall.codeonthego.layouteditor",
			"jetpack-compose-preview.cgp" to "org.appdevforall.composepreview",
			"jvm-tools.cgp" to "com.appdevforall.jvm.plugin",
			"apk-analyzer.cgp" to "com.example.apkanalyzer",
		)

	suspend fun install(
		context: Context,
		repository: () -> PluginRepository,
	) = installationMutex.withLock {
		withContext(Dispatchers.IO) {
			val bundledFiles = context.assets.list(ASSET_DIR).orEmpty().toSet()
			if (bundledFiles.isEmpty()) return@withContext

			val preferences = context.getSharedPreferences("ucas_bundled_addons", Context.MODE_PRIVATE)
			for ((name, id) in addons) {
				if (name !in bundledFiles || preferences.getBoolean(id, false)) continue
				try {
					val staged = File.createTempFile("ucas-addon-", ".cgp", context.cacheDir)
					try {
						context.assets.open("$ASSET_DIR/$name").use { input ->
							staged.outputStream().use { output -> input.copyTo(output) }
						}
						repository().installBundledPluginFromFile(staged, id).getOrThrow()
						if (!preferences.edit().putBoolean(id, true).commit()) {
							logger.warn("Could not record first-run installation for {}", id)
						}
					} finally {
						staged.delete()
					}
				} catch (error: CancellationException) {
					throw error
				} catch (error: Exception) {
					logger.warn("Could not install bundled add-on {}", id, error)
				}
			}
		}
	}
}
