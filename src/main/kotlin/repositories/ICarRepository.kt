package org.delcom.repositories

import org.delcom.entities.Car

interface ICarRepository {
    suspend fun getAll(search: String): List<Car>
    suspend fun getById(carId: String): Car?
    suspend fun create(car: Car): String
    suspend fun update(carId: String, newCar: Car): Boolean
    suspend fun delete(carId: String): Boolean
}