package com.finora.app.domain.service

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ActiveAccountHolder @Inject constructor() {
    private val _selectedAccountId = MutableStateFlow<String?>(null)
    val selectedAccountId: StateFlow<String?> = _selectedAccountId.asStateFlow()

    private val _activeMonthKey = MutableStateFlow(YearMonth.now().toString())
    val activeMonthKey: StateFlow<String> = _activeMonthKey.asStateFlow()

    fun selectAccount(accountId: String) {
        _selectedAccountId.value = accountId
    }

    fun selectMonth(monthKey: String) {
        _activeMonthKey.value = monthKey
    }
}
