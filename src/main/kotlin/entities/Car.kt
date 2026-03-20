package org.delcom.entities

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class Car(
    var id: String = UUID.randomUUID().toString(),
    var name: String,
    var type: String,
    var description: String,
    var pricePerDay: Double,
    var isAvailable: Boolean = true,
    var image: String?,
    var urlImage: String = "",

    @Contextual
    val createdAt: Instant = Clock.System.now(),
    @Contextual
    var updatedAt: Instant = Clock.System.now(),
)