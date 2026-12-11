package com.example.psnisignin

import android.content.Context
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.Executors

internal class TeamsIntegration(context: Context) {
    val account = TeamsAccount(context)
    private val executor = Executors.newSingleThreadExecutor()

    fun notifyAsync(settings: TeamsSettings, message: String, logger: AppLogger) {
        if (!settings.enabled) {
            logger.audit("teams-notification-skipped", "reason=disabled")
            return
        }
        val identity = account.identity(settings.connection)
        executor.execute {
            try {
                if (identity == null) throw IOException("Connect a Microsoft Teams account in Admin Settings.")
                val token = account.accessToken(identity)
                logger.audit("teams-notification-attempt", "target=Channel")
                val destination = "/teams/${TeamsApi.segment(settings.channelTeamId)}/channels/${TeamsApi.segment(settings.channelId)}"
                val body = JSONObject().put("body", JSONObject().put("contentType", "text").put("content", message))
                val receipt = TeamsApi.graph("${TeamsApi.GRAPH}$destination/messages", token, body)
                logger.audit(
                    "teams-notification-success",
                    "target=Channel; destination=$destination; message_id=${receipt.getString("id")}"
                )
            } catch (e: Exception) {
                logger.error("TEAMS_NOTIFICATION_FAILED", "Could not deliver Teams notification (target=Channel)", e)
            }
        }
    }
}
