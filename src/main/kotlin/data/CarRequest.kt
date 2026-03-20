package org.delcom.data

import kotlinx.datetime.Clock
import kotlinx.serialization.Serializable
import org.delcom.entities.Car

@Serializable
data class CarRequest(
    var name: String = "",
    var type: String = "",
    var description: String = "",
    var pricePerDay: Double = 0.0,
    var isAvailable: Boolean = true,
    var image: String? = null,
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "name" to name,
            "type" to type,
            "description" to description,
            "pricePerDay" to pricePerDay,
            "isAvailable" to isAvailable,
            "image" to image,
        )
    }

    fun toEntity(): Car {
        return Car(
            name = name,
            type = type,
            description = description,
            pricePerDay = pricePerDay,
            isAvailable = isAvailable,
            image = image,
            updatedAt = Clock.System.now()
        )
    }
}