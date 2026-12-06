package com.myexpenseslite.domain.usecase

import com.myexpenseslite.domain.model.RecurrenceFrequency
import com.myexpenseslite.domain.model.Template
import com.myexpenseslite.domain.model.TemplateRepeatPlan
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.domain.repository.AccountRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import com.myexpenseslite.domain.repository.TemplateRepository
import com.myexpenseslite.domain.repository.TransactionRepository
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class GenerateDueTemplateTransactionsUseCase @Inject constructor(
    private val templateRepository: TemplateRepository,
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository,
    private val categoryRepository: CategoryRepository,
) {
    private val mutex = Mutex()

    suspend fun execute(today: LocalDate): Int = mutex.withLock {
        val activeTemplates = templateRepository.observeActivePeriodicTemplates().first()
        val accounts = accountRepository.observeAccounts().first().associateBy { it.id }
        val categories = categoryRepository.observeCategories().first().associateBy { it.id }
        var generated = 0
        for (template in activeTemplates) {
            val account = accounts[template.accountId]
            val destination = template.transferToAccountId?.let { accounts[it] }
            val category = template.categoryId?.let { categories[it] }
            val skip = account == null || account.isArchived ||
                (template.type == TransactionType.TRANSFER &&
                    (destination == null || destination.isArchived)) ||
                (template.type != TransactionType.TRANSFER && category?.isArchived == true)
            if (skip) {
                advanceSkipped(template, today)
                continue
            }
            generated += generateForTemplate(template, today)
        }
        generated
    }

    private suspend fun generateForTemplate(template: Template, today: LocalDate): Int {
        if (template.repeatPlan != TemplateRepeatPlan.PERIODIC) return 0
        val startDate = template.startDate ?: return 0
        val frequency = template.frequency ?: return 0
        val endLimit = minDate(template.endDate, today) ?: today
        if (endLimit.isBefore(startDate)) return 0

        var next = nextDueDate(template, startDate, frequency)
        var current = template
        var count = 0
        while (!next.isAfter(endLimit)) {
            val inserted = transactionRepository.recordTemplateOccurrence(
                transaction = Transaction(
                    type = current.type,
                    amountMinor = current.amountMinor,
                    date = next,
                    accountId = current.accountId,
                    categoryId = current.categoryId,
                    transferToAccountId = current.transferToAccountId,
                    note = current.note,
                    templateId = current.id,
                    templateScheduledDate = next,
                ),
                templateId = current.id,
                scheduledDate = next,
            )
            current = current.copy(lastGeneratedDate = next)
            if (inserted) count++
            next = advance(next, frequency)
        }
        return count
    }

    private fun nextDueDate(template: Template, startDate: LocalDate, frequency: RecurrenceFrequency): LocalDate {
        val last = template.lastGeneratedDate ?: return startDate
        return advance(last, frequency)
    }

    private fun advance(date: LocalDate, frequency: RecurrenceFrequency): LocalDate =
        when (frequency) {
            RecurrenceFrequency.DAILY -> date.plusDays(1)
            RecurrenceFrequency.WEEKLY -> date.plusWeeks(1)
            RecurrenceFrequency.MONTHLY -> date.plusMonths(1)
            RecurrenceFrequency.QUARTERLY -> date.plusMonths(3)
            RecurrenceFrequency.YEARLY -> date.plusYears(1)
        }

    /**
     * Advances a skipped archived template to the last scheduled occurrence, not to today.
     * Keeping the recurrence anchor means unarchiving resumes on the normal cadence instead of
     * generating a backlog or shifting monthly/weekly dates.
     */
    private suspend fun advanceSkipped(template: Template, today: LocalDate) {
        if (template.repeatPlan != TemplateRepeatPlan.PERIODIC) return
        val startDate = template.startDate ?: return
        val frequency = template.frequency ?: return
        val endLimit = minDate(template.endDate, today) ?: today
        if (endLimit.isBefore(startDate)) return
        var next = nextDueDate(template, startDate, frequency)
        var lastScheduled: LocalDate? = null
        while (!next.isAfter(endLimit)) {
            lastScheduled = next
            next = advance(next, frequency)
        }
        val last = template.lastGeneratedDate
        if (lastScheduled != null && (last == null || lastScheduled.isAfter(last))) {
            templateRepository.upsert(template.copy(lastGeneratedDate = lastScheduled))
        }
    }

    private fun minDate(a: LocalDate?, b: LocalDate): LocalDate? = when {
        a == null -> b
        a.isBefore(b) -> a
        else -> b
    }
}
