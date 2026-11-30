package com.myexpenseslite.data.repository

import com.myexpenseslite.data.local.dao.AccountDao
import com.myexpenseslite.data.local.mapper.toDomain
import com.myexpenseslite.data.local.mapper.toEntity
import com.myexpenseslite.domain.model.Account
import com.myexpenseslite.domain.repository.AccountRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class AccountRepositoryImpl @Inject constructor(
    private val accountDao: AccountDao,
) : AccountRepository {

    override fun observeAccounts(): Flow<List<Account>> =
        accountDao.observeAccounts().map { entities -> entities.map { it.toDomain() } }

    override fun observeAccount(id: Long): Flow<Account?> =
        accountDao.observeAccount(id).map { it?.toDomain() }

    override suspend fun upsert(account: Account): Long =
        accountDao.insert(account.toEntity())

    override suspend fun delete(account: Account) {
        accountDao.delete(account.toEntity())
    }
}
