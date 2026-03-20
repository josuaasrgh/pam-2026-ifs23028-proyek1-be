package org.delcom.services

import io.ktor.http.*
import io.ktor.http.content.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.util.cio.*
import io.ktor.utils.io.*
import org.delcom.data.AppException
import org.delcom.data.CarRequest
import org.delcom.data.DataResponse
import org.delcom.helpers.ServiceHelper
import org.delcom.helpers.ValidatorHelper
import org.delcom.repositories.ICarRepository
import org.delcom.repositories.IUserRepository
import java.io.File
import java.util.*

class CarService(
    private val userRepo: IUserRepository,
    private val carRepo: ICarRepository
) {
    // Mengambil semua daftar mobil
    suspend fun getAll(call: ApplicationCall) {
        val search = call.request.queryParameters["search"] ?: ""

        val cars = carRepo.getAll(search)

        val response = DataResponse(
            "success",
            "Berhasil mengambil daftar mobil",
            mapOf(Pair("cars", cars))
        )
        call.respond(response)
    }

    // Mengambil data mobil berdasarkan id
    suspend fun getById(call: ApplicationCall) {
        val carId = call.parameters["id"]
            ?: throw AppException(400, "Data mobil tidak valid!")

        val car = carRepo.getById(carId)
            ?: throw AppException(404, "Data mobil tidak tersedia!")

        val response = DataResponse(
            "success",
            "Berhasil mengambil data mobil",
            mapOf(Pair("car", car))
        )
        call.respond(response)
    }

    // Ubah gambar mobil
    suspend fun putImage(call: ApplicationCall) {
        val carId = call.parameters["id"]
            ?: throw AppException(400, "Data mobil tidak valid!")

        ServiceHelper.getAuthUser(call, userRepo)

        val car = carRepo.getById(carId)
            ?: throw AppException(404, "Data mobil tidak tersedia!")

        val request = CarRequest()

        val multipartData = call.receiveMultipart(formFieldLimit = 1024 * 1024 * 5)
        multipartData.forEachPart { part ->
            when (part) {
                is PartData.FileItem -> {
                    val ext = part.originalFileName
                        ?.substringAfterLast('.', "")
                        ?.let { if (it.isNotEmpty()) ".$it" else "" }
                        ?: ""

                    val fileName = UUID.randomUUID().toString() + ext
                    val filePath = "uploads/cars/$fileName"

                    val file = File(filePath)
                    file.parentFile.mkdirs()

                    part.provider().copyAndClose(file.writeChannel())
                    request.image = filePath
                }

                else -> {}
            }
            part.dispose()
        }

        if (request.image == null) {
            throw AppException(404, "Gambar mobil tidak tersedia!")
        }

        val newFile = File(request.image!!)
        if (!newFile.exists()) {
            throw AppException(404, "Gambar mobil gagal diunggah!")
        }

        request.name = car.name
        request.type = car.type
        request.description = car.description
        request.pricePerDay = car.pricePerDay
        request.isAvailable = car.isAvailable

        val isUpdated = carRepo.update(carId, request.toEntity())
        if (!isUpdated) {
            throw AppException(400, "Gagal memperbarui gambar mobil!")
        }

        // Hapus gambar mobil lama
        if (car.image != null) {
            val oldFile = File(car.image!!)
            if (oldFile.exists()) {
                oldFile.delete()
            }
        }

        val response = DataResponse(
            "success",
            "Berhasil mengubah gambar mobil",
            null
        )
        call.respond(response)
    }

    // Menambahkan data mobil
    suspend fun post(call: ApplicationCall) {
        ServiceHelper.getAuthUser(call, userRepo)

        val request = call.receive<CarRequest>()

        val validator = ValidatorHelper(request.toMap())
        validator.required("name", "Nama mobil tidak boleh kosong")
        validator.required("type", "Tipe mobil tidak boleh kosong")
        validator.required("description", "Deskripsi tidak boleh kosong")
        validator.required("pricePerDay", "Harga sewa per hari tidak boleh kosong")
        validator.validate()

        val carId = carRepo.create(request.toEntity())

        val response = DataResponse(
            "success",
            "Berhasil menambahkan data mobil",
            mapOf(Pair("carId", carId))
        )
        call.respond(response)
    }

    // Mengubah data mobil
    suspend fun put(call: ApplicationCall) {
        val carId = call.parameters["id"]
            ?: throw AppException(400, "Data mobil tidak valid!")

        ServiceHelper.getAuthUser(call, userRepo)

        val request = call.receive<CarRequest>()

        val validator = ValidatorHelper(request.toMap())
        validator.required("name", "Nama mobil tidak boleh kosong")
        validator.required("type", "Tipe mobil tidak boleh kosong")
        validator.required("description", "Deskripsi tidak boleh kosong")
        validator.required("pricePerDay", "Harga sewa per hari tidak boleh kosong")
        validator.validate()

        val oldCar = carRepo.getById(carId)
            ?: throw AppException(404, "Data mobil tidak tersedia!")

        request.image = oldCar.image

        val isUpdated = carRepo.update(carId, request.toEntity())
        if (!isUpdated) {
            throw AppException(400, "Gagal memperbarui data mobil!")
        }

        val response = DataResponse(
            "success",
            "Berhasil mengubah data mobil",
            null
        )
        call.respond(response)
    }

    // Menghapus data mobil
    suspend fun delete(call: ApplicationCall) {
        val carId = call.parameters["id"]
            ?: throw AppException(400, "Data mobil tidak valid!")

        ServiceHelper.getAuthUser(call, userRepo)

        val oldCar = carRepo.getById(carId)
            ?: throw AppException(404, "Data mobil tidak tersedia!")

        val isDeleted = carRepo.delete(carId)
        if (!isDeleted) {
            throw AppException(400, "Gagal menghapus data mobil!")
        }

        if (oldCar.image != null) {
            val oldFile = File(oldCar.image!!)
            if (oldFile.exists()) {
                oldFile.delete()
            }
        }

        val response = DataResponse(
            "success",
            "Berhasil menghapus data mobil",
            null
        )
        call.respond(response)
    }

    // Mengambil gambar mobil
    suspend fun getImage(call: ApplicationCall) {
        val carId = call.parameters["id"]
            ?: throw AppException(400, "Data mobil tidak valid!")

        val car = carRepo.getById(carId)
            ?: return call.respond(HttpStatusCode.NotFound)

        if (car.image == null) {
            throw AppException(404, "Mobil belum memiliki gambar")
        }

        val file = File(car.image!!)
        if (!file.exists()) {
            throw AppException(404, "Gambar mobil tidak tersedia")
        }

        call.respondFile(file)
    }
}