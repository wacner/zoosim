package com.wacner.zoosim.data.repository

import com.wacner.zoosim.data.local.dao.UserDao
import com.wacner.zoosim.data.mapper.toDomain
import com.wacner.zoosim.data.mapper.toEntity
import com.wacner.zoosim.domain.model.User
import com.wacner.zoosim.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val userDao: UserDao
) : UserRepository {

    override fun observeActiveUser(): Flow<User?> =
        userDao.observeActiveUser().map { it?.toDomain() }

    override suspend fun getById(id: Long): User? = userDao.getById(id)?.toDomain()

    override suspend fun insert(user: User): Long = userDao.insert(user.toEntity())

    override suspend fun update(user: User) = userDao.update(user.toEntity())

    override suspend fun count(): Int = userDao.count()
}
