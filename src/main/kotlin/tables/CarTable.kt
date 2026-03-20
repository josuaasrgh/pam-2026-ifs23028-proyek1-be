package org.delcom.tables

import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.kotlin.datetime.timestamp

object CarTable : UUIDTable("cars") {
    val name = varchar("name", 100)
    val type = varchar("type", 50)
    val description = text("description")
    val pricePerDay = double("price_per_day")
    val isAvailable = bool("is_available")
    val image = text("image").nullable()
    val createdAt = timestamp("created_at")
    val updatedAt = timestamp("updated_at")
}