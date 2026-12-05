package com.wacner.zoosim.domain.repository

import com.wacner.zoosim.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun observeActiveUser(): Flow<User?>
    suspend fun getById(id: Long): User?
    suspend fun insert(user: User): Long
    suspend fun update(user: User)
    suspend fun count(): Int
}
