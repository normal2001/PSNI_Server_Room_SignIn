package com.example.psnisignin

enum class NotificationProvider(val label: String) {
    SLACK("Slack"), TEAMS("Microsoft Teams");

    override fun toString(): String = label
}

data class TeamsConnection(val tenantId: String, val clientId: String) {
    fun validationError(): String? =
        if (!isGuid(tenantId) || !isGuid(clientId)) "Enter valid Microsoft Entra tenant and application IDs."
        else null
}

data class TeamsSettings(
    val enabled: Boolean,
    val connection: TeamsConnection,
    val channelTeamId: String,
    val channelId: String
) {
    fun validationError(): String? = when {
        (enabled || connection.tenantId.isNotBlank() || connection.clientId.isNotBlank()) &&
            connection.validationError() != null -> connection.validationError()
        channelTeamId.isNotBlank() && !isGuid(channelTeamId) -> "Enter a valid channel team ID."
        enabled && (channelTeamId.isBlank() || channelId.isBlank()) ->
            "A channel team ID and channel ID are required for Teams channel notifications."
        else -> null
    }
}

private val guid = Regex("[0-9a-fA-F]{8}(-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}")

private fun isGuid(value: String): Boolean = guid.matches(value)
