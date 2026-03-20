package org.delcom.module

/**
 * AppModule - Rental Mobil Backend
 * Dibuat oleh: Josua Saragih
 * NIM: 11S23028
 */

import org.delcom.repositories.*
import org.delcom.services.AuthService
import org.delcom.services.CarService
import org.delcom.services.UserService
import org.koin.dsl.module
import io.ktor.server.application.*

fun appModule(application: Application) = module {
    val baseUrl = application.environment.config
        .property("ktor.app.baseUrl")
        .getString()
        .trimEnd('/')

    val jwtSecret = application.environment.config
        .property("ktor.jwt.secret")
        .getString()

    // User Repository
    single<IUserRepository> {
        UserRepository(baseUrl)
    }

    // User Service
    single {
        UserService(get(), get())
    }

    // Refresh Token Repository
    single<IRefreshTokenRepository> {
        RefreshTokenRepository()
    }

    // Auth Service
    single {
        AuthService(jwtSecret, get(), get())
    }

    // Car Repository
    single<ICarRepository> {
        CarRepository(baseUrl)
    }

    // Car Service
    single {
        CarService(get(), get())
    }
}