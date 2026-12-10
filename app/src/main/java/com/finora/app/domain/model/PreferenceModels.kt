package com.finora.app.domain.model

data class AppThemeConfig(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accent: AppAccent = AppAccent.EMERALD,
)

data class NotificationPrefs(
    val enabled: Boolean = true,
    val scheduledPayments: Boolean = true,
    val dailyProfit: Boolean = true,
    val balanceAlerts: Boolean = true,
    val reminderTime: NotificationReminderTime = NotificationReminderTime.MORNING_9,
    val advanceNotice: NotificationAdvanceNotice = NotificationAdvanceNotice.SAME_DAY,
)

data class FinoraNotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val timeLabel: String,
    val category: NotificationCategory,
    val isUnread: Boolean = true,
    val createdAtMillis: Long = 0L,
)
