package com.myexpenseslite.domain.usecase

import com.myexpenseslite.domain.model.RecurringRule
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.repository.RecurringRuleRepository
import com.myexpenseslite.domain.repository.TransactionRepository
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class GenerateDueRecurringTransactionsUseCase @Inject constructor(
    private val recurringRuleRepository: RecurringRuleRepository,
    private val transactionRepository: TransactionRepository,
) {
    private val mutex = Mutex()

    suspend fun execute(today: LocalDate): Int = mutex.withLock {
        val activeRules = recurringRuleRepository.observeActiveRecurringRules().first()
        var generated = 0
        for (rule in activeRules) {
            generated += generateForRule(rule, today)
        }
        generated
    }

    private suspend fun generateForRule(rule: RecurringRule, today: LocalDate): Int {
        val endLimit = minDate(rule.endDate, today) ?: today
        if (endLimit.isBefore(rule.startDate)) return 0

        var next = nextDueDate(rule)
        var current = rule
        var count = 0
        while (!next.isAfter(endLimit)) {
            val inserted = transactionRepository.recordRecurringOccurrence(
                transaction = Transaction(
                    type = current.type,
                    amountMinor = current.amountMinor,
                    date = next,
                    accountId = current.accountId,
                    categoryId = current.categoryId,
                    transferToAccountId = current.transferToAccountId,
                    note = current.note,
                    recurringRuleId = current.id,
                    recurringScheduledDate = next,
                ),
                recurringRuleId = current.id,
                scheduledDate = next,
            )
            current = current.copy(lastGeneratedDate = next)
            if (inserted) count++
            next = advance(next, current.frequency)
        }
        return count
    }

    private fun nextDueDate(rule: RecurringRule): LocalDate {
        val last = rule.lastGeneratedDate ?: return rule.startDate
        return advance(last, rule.frequency)
    }

    private fun advance(date: LocalDate, frequency: com.myexpenseslite.domain.model.RecurrenceFrequency): LocalDate =
        when (frequency) {
            com.myexpenseslite.domain.model.RecurrenceFrequency.DAILY -> date.plusDays(1)
            com.myexpenseslite.domain.model.RecurrenceFrequency.WEEKLY -> date.plusWeeks(1)
            com.myexpenseslite.domain.model.RecurrenceFrequency.MONTHLY -> date.plusMonths(1)
            com.myexpenseslite.domain.model.RecurrenceFrequency.QUARTERLY -> date.plusMonths(3)
            com.myexpenseslite.domain.model.RecurrenceFrequency.YEARLY -> date.plusYears(1)
        }

    private fun minDate(a: LocalDate?, b: LocalDate): LocalDate? = when {
        a == null -> b
        a.isBefore(b) -> a
        else -> b
    }
}
