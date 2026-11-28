package dev.wizpor

import android.content.Context
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Saves uncaught crashes to a file so they can be shown and copied from the app. */
object CrashLog {
    @Volatile private var installed = false

    private fun file(ctx: Context) = File(ctx.applicationContext.filesDir, "crash.log")

    fun install(ctx: Context) {
        if (installed) return
        installed = true
        val app = ctx.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            runCatching {
                val sw = StringWriter()
                e.printStackTrace(PrintWriter(sw))
                val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.UK).format(Date())
                val f = file(app)
                val old = if (f.exists()) f.readText().takeLast(20_000) else ""
                f.writeText(old + "\n=== $stamp v${BuildConfig.VERSION_NAME} thread=${t.name}\n$sw")
            }
            previous?.uncaughtException(t, e)
        }
    }

    fun read(ctx: Context): String? = file(ctx).takeIf { it.exists() }?.readText()?.trim()?.ifEmpty { null }

    fun clear(ctx: Context) { file(ctx).delete() }
}
