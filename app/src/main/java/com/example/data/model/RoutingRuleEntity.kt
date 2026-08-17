package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "routing_rules")
data class RoutingRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String, // DOMAIN, IP_CIDR, GEOSITE, GEOIP, APP
    val value: String, // e.g. "google.com", "192.168.0.0/16", "category-ads", "cn"
    val outbound: String, // DIRECT, PROXY, BLOCK
    val enabled: Boolean = true,
    val orderIndex: Int = 0
)
