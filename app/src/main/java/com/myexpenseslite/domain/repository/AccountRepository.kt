package com.myexpenseslite.domain.repository

import com.myexpenseslite.domain.model.Account
import kotlinx.coroutines.flow.Flow

interface AccountRepository {
    fun observeAccounts(): Flow<List<Account>>
    fun observeAccount(id: Long): Flow<Account?>
    suspend fun upsert(account: Account): Long
    suspend fun delete(account: Account)
}
