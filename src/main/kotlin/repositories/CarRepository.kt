package org.delcom.repositories

import org.delcom.dao.CarDAO
import org.delcom.entities.Car
import org.delcom.helpers.carDAOToModel
import org.delcom.helpers.suspendTransaction
import org.delcom.tables.CarTable
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.lowerCase
import java.util.UUID

class CarRepository(private val baseUrl: String) : ICarRepository {

    override suspend fun getAll(search: String): List<Car> = suspendTransaction {
        if (search.isBlank()) {
            CarDAO
                .all()
                .orderBy(CarTable.createdAt to SortOrder.DESC)
                .map { carDAOToModel(it, baseUrl) }
        } else {
            val keyword = "%${search.lowercase()}%"
            CarDAO
                .find {
                    CarTable.name.lowerCase() like keyword
                }
                .orderBy(CarTable.name to SortOrder.ASC)
                .map { carDAOToModel(it, baseUrl) }
        }
    }

    override suspend fun getById(carId: String): Car? = suspendTransaction {
        CarDAO
            .find { CarTable.id eq UUID.fromString(carId) }
            .limit(1)
            .map { carDAOToModel(it, baseUrl) }
            .firstOrNull()
    }

    override suspend fun create(car: Car): String = suspendTransaction {
        val carDAO = CarDAO.new {
            name = car.name
            type = car.type
            description = car.description
            pricePerDay = car.pricePerDay
            isAvailable = car.isAvailable
            image = car.image
            createdAt = car.createdAt
            updatedAt = car.updatedAt
        }
        carDAO.id.value.toString()
    }

    override suspend fun update(carId: String, newCar: Car): Boolean = suspendTransaction {
        val carDAO = CarDAO
            .find { CarTable.id eq UUID.fromString(carId) }
            .limit(1)
            .firstOrNull()

        if (carDAO != null) {
            carDAO.name = newCar.name
            carDAO.type = newCar.type
            carDAO.description = newCar.description
            carDAO.pricePerDay = newCar.pricePerDay
            carDAO.isAvailable = newCar.isAvailable
            carDAO.image = newCar.image
            carDAO.updatedAt = newCar.updatedAt
            true
        } else {
            false
        }
    }

    override suspend fun delete(carId: String): Boolean = suspendTransaction {
        val rowsDeleted = CarTable.deleteWhere {
            CarTable.id eq UUID.fromString(carId)
        }
        rowsDeleted >= 1
    }
}