package com.example.data.repository

import com.example.data.database.RoutingRuleDao
import com.example.data.model.RoutingRuleEntity
import kotlinx.coroutines.flow.Flow

class RoutingRepository(
    private val routingRuleDao: RoutingRuleDao
) {
    val allRules: Flow<List<RoutingRuleEntity>> = routingRuleDao.getAllRules()

    suspend fun insertRule(rule: RoutingRuleEntity): Long = routingRuleDao.insertRule(rule)

    suspend fun updateRule(rule: RoutingRuleEntity) = routingRuleDao.updateRule(rule)

    suspend fun deleteRule(rule: RoutingRuleEntity) = routingRuleDao.deleteRule(rule)

    suspend fun deleteRuleById(id: Long) = routingRuleDao.deleteRuleById(id)
}
