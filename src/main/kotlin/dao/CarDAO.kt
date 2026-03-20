package org.delcom.dao

import org.delcom.tables.CarTable
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.dao.Entity
import org.jetbrains.exposed.dao.EntityClass
import java.util.UUID

class CarDAO(id: EntityID<UUID>) : Entity<UUID>(id) {
    companion object : EntityClass<UUID, CarDAO>(CarTable)

    var name by CarTable.name
    var type by CarTable.type
    var description by CarTable.description
    var pricePerDay by CarTable.pricePerDay
    var isAvailable by CarTable.isAvailable
    var image by CarTable.image
    var createdAt by CarTable.createdAt
    var updatedAt by CarTable.updatedAt
}