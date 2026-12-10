package com.finora.app.domain.model

private const val HOUR_8_AM = 8
private const val HOUR_9_AM = 9
private const val HOUR_6_PM = 18

enum class AccountType(val label: String) {
    CURRENT("Current Account"),
    SAVINGS("Savings Account"),
}

enum class DisburseType(val label: String) {
    DAILY("Daily"),
    MONTHLY("Monthly"),
}

enum class TxType {
    CREDIT,
    DEBIT,
}

enum class ScheduleFrequency(val label: String) {
    ONE_TIME("Single"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
}

enum class AppAccent(val label: String) {
    EMERALD("Emerald"),
    OCEAN_BLUE("Ocean Blue"),
    MIDNIGHT_GOLD("Midnight Gold"),
}

enum class NotificationReminderTime(val label: String, val hour24: Int) {
    MORNING_8("8:00 AM", HOUR_8_AM),
    MORNING_9("9:00 AM", HOUR_9_AM),
    EVENING_6("6:00 PM", HOUR_6_PM),
}

enum class NotificationAdvanceNotice(val label: String, val daysBefore: Int) {
    SAME_DAY("Same Day", 0),
    ONE_DAY_BEFORE("1 Day Before", 1),
}

enum class NotificationCategory {
    PROFIT,
    SCHEDULE,
    LIMIT,
}
