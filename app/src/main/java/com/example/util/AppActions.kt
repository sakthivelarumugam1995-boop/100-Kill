package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import com.example.BuildConfig

object AppActions {
    const val SUPPORT_EMAIL = "sakthivelarumugam1995@gmail.com"
    const val PLAY_STORE_WEB_URL = "https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}"

    fun shareApp(context: Context, clearedStages: Int, isKingOfBoxing: Boolean) {
        val statusLine = if (isKingOfBoxing) {
            "I earned the King of Boxing crown in 100 Kill!"
        } else if (clearedStages > 0) {
            "I cleared $clearedStages/100 stages in 100 Kill!"
        } else {
            "Step into the ring in 100 Kill — 100-second bouts, 24 fighting skills & 2D/3D 1080p graphics!"
        }
        val shareText = "$statusLine\nPlay 100 Kill on Android: $PLAY_STORE_WEB_URL"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "100 Kill — Boxing Championship")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "Share 100 Kill"))
        }.onFailure {
            Toast.makeText(context, "No share app available.", Toast.LENGTH_SHORT).show()
        }
    }

    fun openPlayStoreListing(context: Context) {
        val marketIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("market://details?id=${BuildConfig.APPLICATION_ID}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        try {
            context.startActivity(marketIntent)
        } catch (_: ActivityNotFoundException) {
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse(PLAY_STORE_WEB_URL),
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching {
                context.startActivity(webIntent)
            }.onFailure {
                Toast.makeText(context, "Play Store unavailable on this device.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun sendFeedbackEmail(
        context: Context,
        rating: Int,
        topic: String,
        message: String,
        renderSummary: String,
    ) {
        val body = buildString {
            appendLine("Rating: ${if (rating > 0) "$rating / 5 stars" else "Not selected"}")
            appendLine("Topic: $topic")
            appendLine()
            appendLine(message.ifBlank { "(No extra notes)" })
            appendLine()
            appendLine("--- Diagnostics ---")
            appendLine("App: 100 Kill v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            appendLine("Render: $renderSummary")
            appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE}, API ${Build.VERSION.SDK_INT})")
        }
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$SUPPORT_EMAIL")
            putExtra(Intent.EXTRA_SUBJECT, "100 Kill v${BuildConfig.VERSION_NAME} Feedback — $topic")
            putExtra(Intent.EXTRA_TEXT, body)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "Send Feedback"))
        }.onFailure {
            Toast.makeText(context, "Email app unavailable. Write to $SUPPORT_EMAIL", Toast.LENGTH_LONG).show()
        }
    }
}
